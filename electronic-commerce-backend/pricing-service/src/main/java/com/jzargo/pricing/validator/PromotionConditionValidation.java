package com.jzargo.pricing.validator;

import com.jzargo.pricing.entity.promotion.conditions.*;
import jakarta.validation.ValidationException;

import java.math.BigDecimal;
import java.util.Objects;

public class PromotionConditionValidation {

    public static void validatePromotionCondition(
            PromotionConditions promotionConditions, Long expectedProductId, Integer expectedShopId
    ) throws ValidationException {

        switch (promotionConditions) {

            case null ->
                    throw  new ValidationException("promotionConditions is null");

            case ItemCartQuantityPromotionCondition condition when condition.getItems() < 1 ->
                    throw new ValidationException("Item cart count in promotion condition cannot be less than 1");

            case ItemProductPromotionCondition condition when (condition.getItems() < 1 || condition.getProductId() != expectedProductId) ->
                    throw new ValidationException(
                            "Item product count in promotion condition cannot be less than 1 or " +
                                    "product id does not match");

            case ItemShopQuantityPromotionCondition condition when (condition.getItemShopQuantity() < 1 || !Objects.equals(condition.getShopId(), expectedShopId)) ->
                    throw new ValidationException(
                            "Item shop count in promotion condition cannot be less than 1 or " +
                                    "shop id does not match");

            case MinOrderAmountPromotionCondition condition when condition.getMinOrderAmount().compareTo(BigDecimal.ZERO) <= 0 ->
                    throw new ValidationException(
                            "Minimum amount in promotion condition cannot be less than 0"
                    );

            case OrPromotionCondition condition -> {
                for (PromotionConditions childCondition : condition.getPromotionConditions()) {
                    validatePromotionCondition(childCondition, expectedProductId, expectedShopId);
                }
            }

            case AndPromotionCondition condition -> {
                for (PromotionConditions childCondition : condition.getPromotionConditions()) {
                    validatePromotionCondition(childCondition, expectedProductId, expectedShopId);
                }
            }

            default -> {}
        }

    }
}
