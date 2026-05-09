package com.orbitronx.xdrop.service;

import com.orbitronx.xdrop.repository.OrderRepository;
import com.orbitronx.xdrop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SellerService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getSellerStats(Long sellerId) {
        long productCount = productRepository.findBySellerId(sellerId).size();
        long orderCount = orderRepository.countOrdersBySellerId(sellerId);
        Double revenue = orderRepository.sumRevenueBySellerId(sellerId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productCount);
        stats.put("totalOrders", orderCount);
        stats.put("totalRevenue", revenue != null ? Math.round(revenue * 100.0) / 100.0 : 0.0);

        log.debug("Stats for seller {}: products={}, orders={}, revenue={}",
                sellerId, productCount, orderCount, revenue);

        return stats;
    }
}
