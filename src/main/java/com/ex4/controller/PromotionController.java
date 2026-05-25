package com.ex4.controller;

import com.ex4.dto.ApplyPromoRequest;
import com.ex4.dto.PromotionRequest;
import com.ex4.entity.Order;
import com.ex4.entity.Promotion;
import com.ex4.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promo")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping
    public ResponseEntity<Promotion> createPromotion(@Valid @RequestBody PromotionRequest request) {
        Promotion promotion = promotionService.createPromotion(request);
        return new ResponseEntity<>(promotion, HttpStatus.CREATED);
    }

    @PostMapping("/apply")
    public ResponseEntity<Order> applyPromotion(@Valid @RequestBody ApplyPromoRequest request) {
        Order order = promotionService.applyPromotion(request.getOrderId(), request.getPromoCode());
        return ResponseEntity.ok(order);
    }
}
