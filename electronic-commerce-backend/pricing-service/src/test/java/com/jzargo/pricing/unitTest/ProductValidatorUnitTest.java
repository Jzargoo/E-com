package com.jzargo.pricing.unitTest;

import com.jzargo.pricing.entity.promotion.conditions.*;
import com.jzargo.pricing.validator.PromotionConditionValidator;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class ProductValidatorUnitTest {

    private static final Long PRODUCT_ID = 10L;
    private static final Integer SHOP_ID = 5;

    private void validate(PromotionConditions condition) {
        PromotionConditionValidator.validatePromotionCondition(condition, PRODUCT_ID, SHOP_ID);
    }

    private void assertInvalid(PromotionConditions condition) {
        assertThrows(ValidationException.class, () -> validate(condition));
    }

    private void assertValid(PromotionConditions condition) {
        assertDoesNotThrow(() -> validate(condition));
    }

    // ---------- helpers ----------

    private ItemCartQuantityPromotionCondition cart(int items) {
        return new ItemCartQuantityPromotionCondition(items);
    }

    private ItemProductPromotionCondition product(int items, Long productId) {
        return new ItemProductPromotionCondition(items, productId);
    }

    private ItemShopQuantityPromotionCondition shop(int quantity, Integer shopId) {
        return new ItemShopQuantityPromotionCondition(quantity, shopId);
    }

    private MinOrderAmountPromotionCondition minAmount(String amount) {
        return new MinOrderAmountPromotionCondition(new BigDecimal(amount));
    }

    private OrPromotionCondition or(PromotionConditions... children) {
        return new OrPromotionCondition(children);
    }

    private AndPromotionCondition and(PromotionConditions... children) {
        return new AndPromotionCondition(children);
    }


    @Test
    void nullCondition_throws() {
        assertInvalid(null);
    }


    @Nested
    class ItemCartQuantity {

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100})
        void itemsLessThanOne_throws(int items) {
            assertInvalid(cart(items));
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 100})
        void itemsAtLeastOne_ok(int items) {
            assertValid(cart(items));
        }
    }


    @Nested
    class ItemProduct {

        @ParameterizedTest
        @ValueSource(ints = {0, -1})
        void itemsLessThanOne_throws(int items) {
            assertInvalid(product(items, PRODUCT_ID));
        }

        @Test
        void productIdMismatch_throws() {
            assertInvalid(product(1, 999L));
        }

        @Test
        void valid_ok() {
            assertValid(product(1, PRODUCT_ID));
        }

        @Test
        void sameLargeProductId_ok() {
            var c = product(1, 1000L);
            assertDoesNotThrow(() ->
                    PromotionConditionValidator.validatePromotionCondition(c, 1000L, SHOP_ID));
        }
    }


    @Nested
    class ItemShopQuantity {

        @ParameterizedTest
        @ValueSource(ints = {0, -1})
        void quantityLessThanOne_throws(int quantity) {
            assertInvalid(shop(quantity, SHOP_ID));
        }

        @Test
        void shopIdMismatch_throws() {
            assertInvalid(shop(1, 999));
        }

        @Test
        void shopIdNull_throws() {
            assertInvalid(shop(1, null));
        }

        @Test
        void valid_ok() {
            assertValid(shop(1, SHOP_ID));
        }

        @Test
        void sameLargeShopId_ok() {
            var c = shop(1, Integer.valueOf(1000));
            assertDoesNotThrow(() ->
                    PromotionConditionValidator.validatePromotionCondition(c, PRODUCT_ID, Integer.valueOf(1000)));
        }
    }


    @Nested
    class MinOrderAmount {

        @ParameterizedTest
        @ValueSource(strings = {"0", "0.00", "-0.01", "-100"})
        void amountZeroOrNegative_throws(String amount) {
            assertInvalid(minAmount(amount));
        }

        @ParameterizedTest
        @ValueSource(strings = {"0.01", "1", "999.99"})
        void positiveAmount_ok(String amount) {
            assertValid(minAmount(amount));
        }
    }


    @Nested
    class Composite {

        @Test
        void or_allValid_ok() {
            assertValid(or(cart(1), minAmount("10")));
        }

        @Test
        void or_oneInvalid_throws() {
            assertInvalid(or(cart(1), cart(0)));
        }

        @Test
        void or_empty_ok() {
            assertValid(or());
        }

        @Test
        void and_allValid_ok() {
            assertValid(and(product(1, PRODUCT_ID), shop(1, SHOP_ID)));
        }

        @Test
        void and_oneInvalid_throws() {
            assertInvalid(and(product(1, PRODUCT_ID), shop(1, 999)));
        }

        @Test
        void and_empty_ok() {
            assertValid(and());
        }

        @Test
        void nested_invalidDeepInside_throws() {
            assertInvalid(and(
                    cart(1),
                    or(minAmount("10"), and(shop(1, SHOP_ID), minAmount("-1")))
            ));
        }

        @Test
        void nested_allValid_ok() {
            assertValid(
                    and(
                            cart(2),
                            or(
                                    minAmount("10"),
                                    and(
                                            product(1, PRODUCT_ID),
                                            shop(3, SHOP_ID)
                                    )
                            )
            ));
        }

        @Test
        void childNull_throws() {
            var c = new OrPromotionCondition(null, null);
            assertInvalid(c);
        }
    }

    @Test
    void trueCondition_ok() {
        assertValid(new TruePromotionCondition());
    }
}

