package com.jzargo.pricing.unitTest;

import com.jzargo.pricing.dto.promotion.PromotionContext;
import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.dto.promotion.action.PromotionAction;
import com.jzargo.pricing.dto.promotion.conditions.PromotionConditions;
import com.jzargo.pricing.entity.promotion.promoCode.ActivePromoCode;
import com.jzargo.pricing.entity.promotion.promoCode.PromoCode;
import com.jzargo.pricing.repository.ActivePromoCodeRepository;
import com.jzargo.pricing.service.PriceCalculatorImpl;
import com.jzargo.pricing.service.PromotionUnitDecider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PriceCalculatorUnitTest {

    @Mock
    private PromotionUnitDecider decider;

    @Mock
    private ActivePromoCodeRepository activePromoCodeRepository;

    @InjectMocks
    private PriceCalculatorImpl calculator;

    private PromotionContext context =  new PromotionContext(
            List.of(
                new PromotionContext.PricingItem(
                        101L,
                        2,
                        2
                )
            ),
            new PromotionContext.UserContext(
                    false,
                    "abc"
            ),
            LocalTime.now(),
            1L,
            null
    );

    @Test
    @DisplayName("No discounts and promos")
    void calculatePrice_noPromotions_noPromoCode() {

        when(decider.findProductBasePrice(101L))
                .thenReturn(new BigDecimal("1000.00"));

        when(decider.findTheMostBenefitableByProductId(any(), any()))
                .thenReturn(null);
        when(decider.findTheMostBenefitableByShopId(any(), any(), any()))
                .thenReturn(null);
        when(decider.findCampaignByProductId(any(), any()))
                .thenReturn(null);

        when(activePromoCodeRepository.findByIdAndUserIdAndStatus(
                any(), any(), eq(Status.ACTIVE)
                )
        ).thenReturn(Optional.empty());

        BigDecimal total = calculator.calculatePrice(context);

        assertThat(total).isEqualByComparingTo("2000.00");

        verify(activePromoCodeRepository).findByIdAndUserIdAndStatus(
                any(), any(), eq(Status.ACTIVE)
        );

    }

    @Test
    @DisplayName("Layer 1 choose the best of product, shop и campaign")
    void calculatePrice_picksBestLayer1Promotion() {

        BigDecimal basePrice = new BigDecimal("1000.00");

        when(decider.findProductBasePrice(101L))
                .thenReturn(basePrice);

        Promotion productPromo = mockPromotion(10L, new BigDecimal("900.00"));
        Promotion shopPromo = mockPromotion(20L, new BigDecimal("750.00"));      // the best
        Promotion campaignPromo = mockPromotion(30L, new BigDecimal("850.00"));


        when(
                decider.findTheMostBenefitableByProductId(any(), any())
        ).thenReturn(productPromo);

        when(
                decider.findTheMostBenefitableByShopId(any(), any(), any())
        ).thenReturn(shopPromo);

        when(
                decider.findCampaignByProductId(any(), any())
        ).thenReturn(campaignPromo);

        when(
                activePromoCodeRepository.findByIdAndUserIdAndStatus(
                        any(), any(), eq(Status.ACTIVE)
                )
        ).thenReturn(Optional.empty());

        BigDecimal total = calculator.calculatePrice(context);

        assertThat(total).isEqualByComparingTo("1500.00");

        verify(shopPromo.getActions(), atLeastOnce())
                .calculatePromotionPrice(basePrice, context);
    }

    @Test
    @DisplayName("Layer 2 apply a promo")
    void calculatePrice_appliesActivePromoCode_whenConditionMet() {

        when(decider.findProductBasePrice(any()))
                .thenReturn(new BigDecimal("5000.00"));
        when(decider.findTheMostBenefitableByProductId(any(), any())).thenReturn(null);
        when(decider.findTheMostBenefitableByShopId(any(), any(), any())).thenReturn(null);
        when(decider.findCampaignByProductId(any(), any())).thenReturn(null);

        Promotion orderPromo = mock(Promotion.class);
        PromotionConditions conditions = mock(PromotionConditions.class);
        PromotionAction actions = mock(PromotionAction.class);

        when(orderPromo.getConditions()).thenReturn(conditions);
        when(orderPromo.getActions()).thenReturn(actions);
        when(conditions.checkCondition(any())).thenReturn(true);
        when(actions.calculatePromotionPrice(eq(new BigDecimal("10000.00")), eq(context)))
                .thenReturn(new BigDecimal("4500.00"));

        PromoCode promoCode = mock(PromoCode.class);
        when(promoCode.getPromotion()).thenReturn(orderPromo);

        ActivePromoCode active = mock(ActivePromoCode.class);
        when(active.getPromoCode()).thenReturn(promoCode);

        when(activePromoCodeRepository.findByIdAndUserIdAndStatus(
                any(), any(),  eq(Status.ACTIVE) )
        ).thenReturn(Optional.of(active));

        BigDecimal total = calculator.calculatePrice(context);

        assertThat(total).isEqualByComparingTo("4500.00");

        verify(actions).calculatePromotionPrice(new BigDecimal("10000.00"), context);
    }

    @Test
    @DisplayName("Layer 2 should not apply a promo")
    void calculatePrice_skipsPromoCode_whenConditionNotMet() {

        when(decider.findProductBasePrice(any()))
                .thenReturn(new BigDecimal("5000.00"));

        when(decider.findTheMostBenefitableByProductId(any(), any()))
                .thenReturn(null);

        when(decider.findTheMostBenefitableByShopId(any(), any() , any()))
                .thenReturn(null);

        when(decider.findCampaignByProductId(any(), any()))
                .thenReturn(null);

        Promotion orderPromo = mock(Promotion.class);
        PromotionConditions conditions = mock(PromotionConditions.class);
        PromotionAction actions = mock(PromotionAction.class);

        when(orderPromo.getConditions()).thenReturn(conditions);
        when(conditions.checkCondition(any())).thenReturn(false);

        PromoCode promoCode = mock(PromoCode.class);
        when(promoCode.getPromotion()).thenReturn(orderPromo);

        ActivePromoCode active = mock(ActivePromoCode.class);
        when(active.getPromoCode()).thenReturn(promoCode);

        when(activePromoCodeRepository.findByIdAndUserIdAndStatus(
                any(), any(), eq(Status.ACTIVE))
        ).thenReturn(Optional.of(active));

        BigDecimal total = calculator.calculatePrice(context);

        assertThat(total).isEqualByComparingTo("10000.00");
        verify(actions, never()).calculatePromotionPrice(any(), any());
    }

    @Test
    @DisplayName("Promo is not found")
    void calculatePrice_promoCodeNotFoundForUser_returnsLayer1Subtotal() {

        when(decider.findProductBasePrice(any()))
                .thenReturn(new BigDecimal("1200.00"));

        when(decider.findTheMostBenefitableByProductId(any(), any()))
                .thenReturn(null);

        when(decider.findTheMostBenefitableByShopId(any(), any(), any()))
                .thenReturn(null);

        when(decider.findCampaignByProductId(any(), any()))
                .thenReturn(null);

        when(activePromoCodeRepository.findByIdAndUserIdAndStatus(
                any(), any(), eq(Status.ACTIVE))
        ).thenReturn(Optional.empty());

        BigDecimal total = calculator.calculatePrice(context);

        assertThat(total).isEqualByComparingTo("2400.00");
    }

    private Promotion mockPromotion(Long id, BigDecimal calculatedPrice) {
        Promotion promo = mock(Promotion.class);
        PromotionAction actions = mock(PromotionAction.class);


        when(promo.getActions()).thenReturn(actions);

        when(actions.calculatePromotionPrice(any(), any())).thenReturn(calculatedPrice);

        return promo;
    }
}