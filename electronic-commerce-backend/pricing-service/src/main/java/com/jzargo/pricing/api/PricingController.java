package com.jzargo.pricing.api;

import com.jzargo.pricing.dto.PromotionContext;
import com.jzargo.pricing.service.PriceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/pricing/api/1.0")
public class PricingController {

    private final PriceService priceService;

    public PricingController(PriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping()
    public ResponseEntity<BigDecimal> calculatePrice(@RequestParam PromotionContext context) {
        return ResponseEntity.ok(priceService.calculatePrice(context));
    }

}
