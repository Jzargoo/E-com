package com.jzargo.pricing.api;

import com.jzargo.pricing.dto.DiscountCreateAndUpdateDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/discount")
public class DiscountController {
    @PostMapping
    public ResponseEntity<Long> publishDiscount(
            @Validated @RequestBody DiscountCreateAndUpdateDto discountCreateAndUpdateDto,
            @AuthenticationPrincipal Jwt jwt){

    }
}
