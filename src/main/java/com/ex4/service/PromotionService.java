package com.ex4.service;

import com.ex4.dto.PromotionRequest;
import com.ex4.entity.Order;
import com.ex4.entity.Promotion;
import com.ex4.exception.BusinessException;
import com.ex4.repository.OrderRepository;
import com.ex4.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PromotionService {

    private static final Logger logger = LoggerFactory.getLogger(PromotionService.class);

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Promotion createPromotion(PromotionRequest request) {
        logger.info("Creating new promotion with code: {}", request.getCode());

        // Check if code already exists
        if (promotionRepository.findByCode(request.getCode()).isPresent()) {
            throw new BusinessException("Mã khuyến mãi '" + request.getCode() + "' đã tồn tại trong hệ thống", "PROMO_INVALID");
        }

        Promotion promotion = Promotion.builder()
                .code(request.getCode())
                .discountPercent(request.getDiscountPercent())
                .isActive(request.getIsActive())
                .build();

        return promotionRepository.save(promotion);
    }

    @Transactional
    public Order applyPromotion(Long orderId, String promoCode) {
        logger.info("Applying promo code '{}' to order ID {}", promoCode, orderId);

        // Simulated traps (Bẫy dữ liệu)
        if ("EXPIRED".equalsIgnoreCase(promoCode)) {
            logger.warn("Simulated trap hit: promoCode is 'EXPIRED'. Throwing BusinessException.");
            throw new BusinessException("Mã khuyến mãi đã hết hạn", "PROMO_INVALID");
        }
        if ("CRASH".equalsIgnoreCase(promoCode)) {
            logger.error("Simulated trap hit: promoCode is 'CRASH'. Throwing NullPointerException.");
            throw new NullPointerException("Simulated internal system crash!");
        }

        // 1. Fetch promotion
        Promotion promotion = promotionRepository.findByCode(promoCode)
                .orElseThrow(() -> {
                    logger.warn("Promo code '{}' not found in database", promoCode);
                    return new BusinessException("Mã khuyến mãi không tồn tại", "PROMO_INVALID");
                });

        // 2. Check active status
        if (!Boolean.TRUE.equals(promotion.getIsActive())) {
            logger.warn("Promo code '{}' is inactive", promoCode);
            throw new BusinessException("Mã khuyến mãi đã hết hạn hoặc bị vô hiệu hóa", "PROMO_INVALID");
        }

        // 3. Fetch order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    logger.warn("Order with ID {} not found", orderId);
                    return new BusinessException("Đơn hàng không tồn tại", "PROMO_INVALID");
                });

        // 4. Calculate discount
        double discountPercent = promotion.getDiscountPercent();
        double discountAmount = order.getTotalAmount() * (discountPercent / 100.0);
        double finalAmount = order.getTotalAmount() - discountAmount;

        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);

        logger.info("Promo code applied successfully. Discount amount: {}, Final amount: {}", discountAmount, finalAmount);
        return orderRepository.save(order);
    }
}
