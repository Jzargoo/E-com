package com.jzargo.pricing.api;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import com.jzargo.pricing.service.PriceCalculator;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalTime;

@RestController
@RequestMapping("/pricing/api/1.0")
public class PricingController {

    private final PriceCalculator calculator;

    public PricingController(PriceCalculator calculator) {
        this.calculator = calculator;
    }

    @GetMapping
    public ResponseEntity<BigDecimal> calculatePrice(
            @RequestParam @Validated PromotionContext context,
            @AuthenticationPrincipal Jwt jwt
            ) {

        String userId = jwt.getSubject();

        Boolean vip = jwt.getClaimAsBoolean("vip");

        context.setUser(
                new PromotionContext.UserContext(
                        vip, userId
                )
        );

        context.setTime(
                LocalTime.now()
        );

        return ResponseEntity.ok(calculator.calculatePrice(context));
    }

}
