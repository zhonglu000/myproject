package cn.edu.scnu.service;

import cn.edu.scnu.entity.VipOrder;
import cn.edu.scnu.repository.VipOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

@Service
public class VipService {

    @Autowired
    private VipOrderRepository vipOrderRepository;

    // ... existing code ...
    @Transactional
    public VipOrder createOrder(Long userId, Integer months, BigDecimal price) {
        VipOrder order = new VipOrder();
        order.setUserId(userId);
        order.setMonths(months);
        // 保留两位小数
        order.setPrice(price.setScale(2, RoundingMode.HALF_UP));
        order.setStatus("PENDING");
        order.setCreateTime(new Date());
        return vipOrderRepository.save(order);
    }
// ... existing code ...
}
