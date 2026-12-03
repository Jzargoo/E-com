package com.jzargo.pricing.api;

import com.jzargo.pricing.dto.DiscountCreateAndUpdateDto;
import com.jzargo.pricing.exception.ShopDoesNotOwnDiscount;
import com.jzargo.pricing.service.PromotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotion")
public class PromotionController {
    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @PostMapping
    public ResponseEntity<Long> publishDiscount(
            @Validated @RequestBody DiscountCreateAndUpdateDto discountCreateAndUpdateDto,
            @AuthenticationPrincipal Jwt jwt){
        Integer shopId = jwt.getClaim("shop_id");

        Long l = promotionService.addDiscount(discountCreateAndUpdateDto, shopId);

        return ResponseEntity.ok(l);
    }

    @DeleteMapping("delete/{productId}")
    public ResponseEntity<Void> cancelDiscount(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long discountId) throws ShopDoesNotOwnDiscount {

        Integer shopId = jwt.getClaim("shop_id");

        promotionService.cancelDiscount(discountId, shopId);

        return ResponseEntity.ok().build();
    }
}
