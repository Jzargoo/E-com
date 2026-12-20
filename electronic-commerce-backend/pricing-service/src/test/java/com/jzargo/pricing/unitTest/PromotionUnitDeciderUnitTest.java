package com.jzargo.pricing.unitTest;

import com.jzargo.pricing.dto.PromotionContext;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.entity.ProductInfo;
import com.jzargo.pricing.entity.Status;
import com.jzargo.pricing.entity.promotion.ProductPromotionTarget;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.entity.promotion.action.ChainedPromotionAction;
import com.jzargo.pricing.entity.promotion.action.FixedPromotionAction;
import com.jzargo.pricing.entity.promotion.action.PercentagePromotionAction;
import com.jzargo.pricing.entity.promotion.conditions.FalsePromotionCondition;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.ProductInfoRepository;
import com.jzargo.pricing.repository.ProductPromotionTargetRepository;
import com.jzargo.pricing.service.PromotionUnitDeciderImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PromotionUnitDeciderUnitTest {
    @Mock
    private ProductPromotionTargetRepository productPromotionTargetRepository;
    @Mock
    private ProductInfoRepository repository;

    @InjectMocks
    private PromotionUnitDeciderImpl promotionUnitDecider;

    @Test
    public void test_findTheMostBenefitableByProductId(){

        Promotion p1 = basePromotion(1, Status.ACTIVE, "40000");

        ProductPromotionTarget target1 = ProductPromotionTarget.builder()
                .productId(100L)
                .shopId(1)
                .build();

        p1.setActions(
                new PercentagePromotionAction(
                        new BigDecimal(10),
                        new BigDecimal(0)
                )
        );

        p1.setProductPromotionTarget(target1);

        Promotion p2 = basePromotion(1, Status.ACTIVE, "20000");

        p2.setActions(
                new FixedPromotionAction(new BigDecimal(1000),  new BigDecimal(100))
        );

        ProductPromotionTarget target2 = ProductPromotionTarget.builder()
                .productId(100L)
                .shopId(1)
                .build();

        p2.setProductPromotionTarget(target2);

        Promotion p3 = basePromotion(1, Status.ARCHIVED, "10000");

        p3.setStoppedAt(Instant.now());

        ProductPromotionTarget target3 = ProductPromotionTarget.builder()
                .productId(100L)
                .shopId(1)
                .build();


        p3.setProductPromotionTarget(target3);

        p3.setActions(
            new FixedPromotionAction(new BigDecimal(5000),  new BigDecimal(100))
        );

        Promotion p4 = basePromotion(1, Status.ACTIVE, "10000");

        p4.setConditions(
                new FalsePromotionCondition()
        );

        ProductPromotionTarget target4 = ProductPromotionTarget.builder()
                .productId(100L)
                .shopId(1)
                .build();

        p4.setActions(

                new ChainedPromotionAction(

                        new PercentagePromotionAction(
                                new BigDecimal(20),
                                new  BigDecimal(100)
                        ),

                        new FixedPromotionAction(
                                new  BigDecimal("1000.0"),
                                new  BigDecimal("100.0")
                        )

                )
        );

        p4.setProductPromotionTarget(target4);

        when(
                productPromotionTargetRepository.findAllByProductId(any())
        ).thenReturn(
                List.of(
                        target1, target2, target3, target4
                )
        );

        ProductInfo info = ProductInfo.builder()
                .productId(10L)
                .shopId(1)
                .build();

        info.addBasePrice(
                BasePriceHistory.builder()
                        .price(new BigDecimal(5000))
                        .createdAt(Instant.now().minus(100, ChronoUnit.SECONDS))
                        .build()
        );

        when(
                repository.findByProductId(any())
        ).thenReturn(
                Optional.of(info)
        );

        Promotion theMostBenefitableByProductId =
                promotionUnitDecider.findTheMostBenefitableByProductId(new PromotionContext(), 10L);

        Assertions.assertNotNull(theMostBenefitableByProductId);

        Assertions.assertEquals(p2, theMostBenefitableByProductId);
    }

    @Test
    public void test_findTheMostBenefitableByProductId_null(){

        when(
                productPromotionTargetRepository.findAllByProductId(any())
        ).thenReturn(List.of());

        ProductInfo info = ProductInfo.builder()
                .productId(10L)
                .shopId(1)
                .build();

        info.addBasePrice(
                BasePriceHistory.builder()
                        .price(new BigDecimal(5000))
                        .createdAt(Instant.now().minus(100, ChronoUnit.SECONDS))
                        .build()
        );


        when(
                repository.findByProductId(any())
        ).thenReturn(
                Optional.of(info)
        );

        Promotion theMostBenefitableByProductId = promotionUnitDecider.findTheMostBenefitableByProductId(
                        new PromotionContext(), 10L
        );

        Assertions.assertNull(theMostBenefitableByProductId);
    }

    @Test
    public void test_findProductBasePrice_multiple(){

        BasePriceHistory bph1 = BasePriceHistory.builder()
                .price(BigDecimal.TEN)
                .createdAt(
                        Instant.now().minus(100, ChronoUnit.SECONDS)
                )
                .id(1L)
                .build();

        BasePriceHistory bph2 = BasePriceHistory.builder()
                .price(new BigDecimal(18))
                .createdAt(
                        Instant.now().plus(19, ChronoUnit.SECONDS)
                )
                .id(2L)
                .build();

        BasePriceHistory bph3 = BasePriceHistory.builder()
                .price(new BigDecimal(15))
                .createdAt(
                        Instant.now().plus(200, ChronoUnit.SECONDS)
                )
                .id(3L)
                .build();

        ProductInfo info = ProductInfo.builder()
                .productId(10L)
                .shopId(1)
                .build();

        info.addBasePrice(bph1);
        info.addBasePrice(bph2);
        info.addBasePrice(bph3);

        when(
                repository.findByProductId(any())
        ).thenReturn(
                Optional.of(info)
        );

        BigDecimal productBasePrice = promotionUnitDecider.findProductBasePrice(10L);

        Assertions.assertNotNull(productBasePrice);

        Assertions.assertEquals(bph3.getPrice(), productBasePrice);
    }



    private Promotion basePromotion(int priority, Status status, String budgetLimit) {
        return Promotion.builder()
                .priority(priority)
                .status(status)
                .budgetLimit(new BigDecimal(budgetLimit))
                .budgetUsed(BigDecimal.ZERO)
                .build();
    }
}
