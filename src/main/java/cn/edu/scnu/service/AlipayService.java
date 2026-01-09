package cn.edu.scnu.service;

import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import cn.edu.scnu.config.AliPayConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AlipayService {
    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private AliPayConfig aliPayConfig;

    public String createPayment(String orderId, String amount, String subject) {
        try {
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(aliPayConfig.getNotifyUrl());
            request.setReturnUrl(aliPayConfig.getReturnUrl());

            // 构建请求参数
            String bizContent = "{" +
                    "\"out_trade_no\":\"" + orderId + "\"," +
                    "\"total_amount\":\"" + amount + "\"," +
                    "\"subject\":\"" + subject + "\"," +
                    "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
                    "}";
            request.setBizContent(bizContent);

            // 调用支付宝接口
            String form = alipayClient.pageExecute(request).getBody();
            return form;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
} 