package com.jzargo.pricing.service;


import com.jzargo.pricing.entity.EffectivePrice;
import com.jzargo.pricing.repository.EffectivePriceRepository;
import com.jzargo.pricing.repository.PromotionTargetRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PriceServiceImpl implements PriceService {

    private final EffectivePriceRepository effectivePriceRepository;
    private final PromotionTargetRepository promotionTargetRepository;

    public PriceServiceImpl(EffectivePriceRepository effectivePriceRepository, PromotionTargetRepository promotionTargetRepository) {
        this.effectivePriceRepository = effectivePriceRepository;
        this.promotionTargetRepository = promotionTargetRepository;
    }

    @Override
    public BigDecimal calculatePrice(Long productId) {
        return effectivePriceRepository.findByProductId(productId)
                .map(EffectivePrice::getFinalPrice)
                .orElseGet(
                        () -> {
                            promotionTargetRepository.findAllBy
                            return BigDecimal.ZERO;
                        }
                );

    }

}