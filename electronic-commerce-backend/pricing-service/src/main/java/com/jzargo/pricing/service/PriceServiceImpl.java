package com.jzargo.pricing.service;


import com.jzargo.pricing.entity.EffectivePrice;
import com.jzargo.pricing.repository.EffectivePriceRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PriceServiceImpl implements PriceService {

    private final EffectivePriceRepository effectivePriceRepository;

    public PriceServiceImpl(EffectivePriceRepository effectivePriceRepository) {
        this.effectivePriceRepository = effectivePriceRepository;
    }

    @Override
    public BigDecimal calculatePrice(Long productId) {
        return effectivePriceRepository.findByProductId(productId)
                .map(EffectivePrice::getFinalPrice)
                .orElseGet(
                        () -> {

                            return BigDecimal.ZERO;
                        }
                );

    }

}