package com.jzargo.pricing.api;

import com.jzargo.pricing.repository.EffectivePriceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/pricing/api/1.0")
public class PricingController {

    @GetMapping("/{id}")
    public ResponseEntity<BigDecimal> calculatePrice(@PathVariable Long productId) {
        return
    }

}
