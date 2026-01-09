package cn.edu.scnu.controller;

import cn.edu.scnu.config.AliPayConfig;
import cn.edu.scnu.entity.Orders;
import cn.edu.scnu.dao.OrdersMapper;
import cn.edu.scnu.entity.TbUser;
import cn.edu.scnu.mapper.UserMapper;
import cn.edu.scnu.service.OrdersService;
import cn.edu.scnu.service.UserService;
import cn.hutool.json.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/alipay")
public class AliPayController {

    private static final Logger logger = LoggerFactory.getLogger(AliPayController.class);
    private static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String FORMAT = "JSON";
    private static final String CHARSET = "UTF-8";
    private static final String SIGN_TYPE = "RSA2";

    @Resource
    private AliPayConfig aliPayConfig;

    @Resource
    private OrdersMapper ordersMapper;

    @Autowired
    private OrdersService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/pay")
    @ResponseBody
    public void pay(AliPay aliPay,
                    @RequestParam("amount") double amount,
                    @RequestParam("subject") String subject,
                    HttpServletResponse httpResponse, HttpSession session) throws Exception {
        try {
            logger.info("收到支付请求 - 金额: {}, 商品: {}", amount, subject);
            // 参数校验
            if (amount <= 0 || subject == null || subject.isEmpty()) {
                httpResponse.setContentType("text/html;charset=UTF-8");
                httpResponse.getWriter().write("参数错误：金额和商品名称不能为空");
                return;
            }
            // 获取当前用户
            TbUser user = (TbUser) session.getAttribute("user");
            if (user == null) {
                httpResponse.setContentType("text/html;charset=UTF-8");
                httpResponse.getWriter().write("请先登录后再购买！");
                httpResponse.getWriter().flush();
                httpResponse.getWriter().close();
                return;
            }
            // 赋值前端参数到AliPay对象，确保金额和商品名正确
            aliPay.setTotalAmount(amount);
            aliPay.setSubject(subject);
            // 生成订单号
            String uniqueOrderId = UUID.randomUUID().toString().replace("-", "");
            logger.info("生成订单号: {}", uniqueOrderId);
            // 日志打印
            System.out.println("subject=" + aliPay.getSubject());
            System.out.println("totalAmount=" + aliPay.getTotalAmount());
            System.out.println("userId=" + user.getUserId());
            // 插入订单到数据库，补全必填字段
            Orders order = new Orders();
            order.setOrderId(uniqueOrderId);
            order.setName(aliPay.getSubject() != null ? aliPay.getSubject() : "未知商品");
            order.setTotal(java.math.BigDecimal.valueOf(aliPay.getTotalAmount()));
            order.setUserId(user.getUserId());
            order.setCreateTime(new java.util.Date());
            order.setState("待支付");
            order.setGoodsId(1); // 如有实际商品ID请替换
            try {
                ordersMapper.insert(order);
            } catch (Exception e) {
                httpResponse.setContentType("text/html;charset=UTF-8");
                httpResponse.getWriter().write("订单保存失败：" + e.getMessage());
                httpResponse.getWriter().flush();
                httpResponse.getWriter().close();
                return;
            }
            // 调用支付宝
            AlipayClient alipayClient = new DefaultAlipayClient(GATEWAY_URL, aliPayConfig.getAppId(),
                    aliPayConfig.getAppPrivateKey(), FORMAT, CHARSET, aliPayConfig.getAlipayPublicKey(), SIGN_TYPE);
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(aliPayConfig.getNotifyUrl());
            request.setReturnUrl(aliPayConfig.getReturnUrl());
            JSONObject bizContent = new JSONObject();
            bizContent.set("out_trade_no", uniqueOrderId);
            bizContent.set("total_amount", aliPay.getTotalAmount());
            bizContent.set("subject", aliPay.getSubject());
            bizContent.set("product_code", "FAST_INSTANT_TRADE_PAY");
            request.setBizContent(bizContent.toString());
            String form = "";
            try {
                form = alipayClient.pageExecute(request).getBody();
            } catch (AlipayApiException e) {
                logger.error("创建支付表单失败", e);
            }
            httpResponse.setContentType("text/html;charset=" + CHARSET);
            httpResponse.getWriter().write(form);
            httpResponse.getWriter().flush();
            httpResponse.getWriter().close();
        } catch (Exception e) {
            logger.error("支付处理异常", e);
            httpResponse.setContentType("text/html;charset=UTF-8");
            httpResponse.getWriter().write("系统错误：" + e.getMessage());
            httpResponse.getWriter().flush();
            httpResponse.getWriter().close();
        }
    }

    @PostMapping("/notify")
    @ResponseBody
    public String payNotify(HttpServletRequest request) throws Exception {
        if ("TRADE_SUCCESS".equals(request.getParameter("trade_status"))) {
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            for (String name : requestParams.keySet()) {
                params.put(name, request.getParameter(name));
            }
            String outTradeNo = params.get("out_trade_no");
            String alipayTradeNo = params.get("trade_no");
            String sign = params.get("sign");
            String content = AlipaySignature.getSignCheckContentV1(params);
            boolean checkSignature = AlipaySignature.rsa256CheckContent(content, sign, aliPayConfig.getAlipayPublicKey(), CHARSET);
            if (checkSignature) {
                QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("order_id", outTradeNo);
                Orders orders = ordersMapper.selectOne(queryWrapper);
                if (orders != null) {
                    orders.setAlipayNo(alipayTradeNo);
                    orders.setPayTime(new Date());
                    orders.setState("已支付");
                    ordersMapper.updateById(orders);
                    TbUser user = userMapper.selectById(orders.getUserId());
                    if (user != null && orders.getGoodsId() == 1) {
                        logger.info("用户{}购买会员成功", user.getUsername());
                        user.setIsVip(1);
                        userService.updateById(user);
                    }
                }
            }
        }
        return "success";
    }

    @GetMapping("/notify")
    @ResponseBody
    public String notify(@RequestParam String trade_status,
                         @RequestParam String out_trade_no,
                         @RequestParam String trade_no) {
        logger.info("收到支付宝异步通知 - 订单号: {}, 交易号: {}, 状态: {}", out_trade_no, trade_no, trade_status);
        // 处理异步通知
        if ("TRADE_SUCCESS".equals(trade_status)) {
            // 支付成功，更新订单状态
            // TODO: 更新订单状态
            return "success";
        }
        return "fail";
    }

    @GetMapping("/return")
    @ResponseBody
    public String returnUrl(@RequestParam String trade_status,
                            @RequestParam String out_trade_no,
                            @RequestParam String trade_no) {
        logger.info("收到支付宝同步返回 - 订单号: {}, 交易号: {}, 状态: {}", out_trade_no, trade_no, trade_status);
        // 处理同步返回
        if ("TRADE_SUCCESS".equals(trade_status)) {
            return "支付成功";
        }
        return "支付失败";
    }
}
