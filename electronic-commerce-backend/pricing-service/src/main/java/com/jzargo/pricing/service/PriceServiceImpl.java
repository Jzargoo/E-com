package com.jzargo.pricing.service;


import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.entity.promotion.PromotionTarget;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.PromotionTargetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PriceServiceImpl implements PriceService {

    private final EffectivePriceRepository effectivePriceRepository;
    private final PromotionTargetRepository promotionTargetRepository;
    private final BasePriceHistoryRepository basePriceHistoryRepository;

    public PriceServiceImpl(EffectivePriceRepository effectivePriceRepository, PromotionTargetRepository promotionTargetRepository, BasePriceHistoryRepository basePriceHistoryRepository) {
        this.effectivePriceRepository = effectivePriceRepository;
        this.promotionTargetRepository = promotionTargetRepository;
        this.basePriceHistoryRepository = basePriceHistoryRepository;
    }

    @Override
    @Transactional
    public BigDecimal calculatePrice(Long productId) {
        return effectivePriceRepository.findByProductId(productId)
                .map(EffectivePrice::getFinalPrice)
                .orElse(
                        calculateEffectivePrice(productId)
                );

    }


    private BigDecimal calculateEffectivePrice(Long productId) {
        List<Promotion> candidates =
                promotionTargetRepository.findAllByProductId(productId)
                        .stream()
                        .map(PromotionTarget::getPromotion).toList();

        Optional<BasePriceHistory> basePrice = basePriceHistoryRepository.findByProductId(productId);

        Map<Integer, Promotion> winners = candidates.stream()
                .collect(
                        grouping
                )
        return BigDecimal.ZERO;

    }

}