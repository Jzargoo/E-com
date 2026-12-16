package com.jzargo.pricing.service;

import com.jzargo.pricing.dto.DiscountCreateAndUpdateDto;
import com.jzargo.pricing.entity.promotion.ProductPromotionTarget;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.entity.promotion.ShopPromotionTarget;
import com.jzargo.pricing.exception.ShopDoesNotOwnDiscount;
import com.jzargo.pricing.mapper.PromotionCreateAndUpdateMapper;
import com.jzargo.pricing.repository.PromotionRepository;
import com.jzargo.pricing.validator.PromotionConditionValidator;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly=true)
public class PromotionServiceImpl implements PromotionService {
    private final PromotionCreateAndUpdateMapper promotionCreateAndUpdateMapper;
    private final PromotionRepository promotionRepository;

    public PromotionServiceImpl(PromotionCreateAndUpdateMapper promotionCreateAndUpdateMapper, PromotionRepository promotionRepository) {
        this.promotionCreateAndUpdateMapper = promotionCreateAndUpdateMapper;
        this.promotionRepository = promotionRepository;
    }

    @Override
    @Transactional
    public Long addDiscount(
            DiscountCreateAndUpdateDto request, Integer shopId
    ) throws ValidationException {

        PromotionConditionValidator.validatePromotionCondition(request.getConditions(), request.getProductId(), shopId);
        Promotion map = promotionCreateAndUpdateMapper.map(request);

        switch (request.getType()) {

            case PRODUCT_LEVEL -> map.setProductPromotionTarget(
                    ProductPromotionTarget.builder()
                            .productId(request.getProductId())
                            .shopId(shopId)
                            .build()
            );

            case SHOP_LEVEL -> map.setShopPromotionTarget(
                    ShopPromotionTarget.builder()
                            .shopId(shopId)
                            .build()
            );

        }

        Promotion save = promotionRepository.save(map);

        return save.getId();
    }

    @Override
    @Transactional
    public void cancelDiscount(Long discountId, Integer shopId) throws ShopDoesNotOwnDiscount {

        Promotion promotion = promotionRepository.findById(discountId).orElseThrow();

        if (
                (
                        promotion.getProductPromotionTarget() == null ||
                                !promotion.getProductPromotionTarget().getShopId().equals(shopId)

                ) || (
                        promotion.getShopPromotionTarget() == null ||
                                !promotion.getShopPromotionTarget().getShopId().equals(shopId)

                )
        ) {
            throw new ShopDoesNotOwnDiscount();
        }

        promotionRepository.deleteById(discountId);
    }

}