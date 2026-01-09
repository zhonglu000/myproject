package cn.edu.scnu.controller;

import cn.edu.scnu.entity.VipOrder;
import cn.edu.scnu.service.VipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/vip")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST})
public class VipController {

    private static final Logger logger = LoggerFactory.getLogger(VipController.class);

    @Autowired
    private VipService vipService;

    @PostMapping("/purchase")
    public ResponseEntity<?> purchaseVip(@RequestParam Long userId,
                                         @RequestParam Integer months,
                                         @RequestParam BigDecimal price) {
        try {
            // 确保价格保留两位小数
            price = price.setScale(2, BigDecimal.ROUND_HALF_UP);
            VipOrder order = vipService.createOrder(userId, months, price);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "购买成功");
            response.put("orderId", order.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("VIP购买失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "购买失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}