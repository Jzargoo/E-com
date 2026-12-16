package com.jzargo.pricing.integrationTests;

import com.jzargo.pricing.dto.DiscountCreateAndUpdateDto;
import com.jzargo.pricing.dto.PromotionType;
import com.jzargo.pricing.entity.promotion.Promotion;
import com.jzargo.pricing.entity.promotion.action.ChainedPromotionAction;
import com.jzargo.pricing.entity.promotion.action.FixedPromotionAction;
import com.jzargo.pricing.entity.promotion.action.PercentagePromotionAction;
import com.jzargo.pricing.entity.promotion.conditions.TruePromotionCondition;
import com.jzargo.pricing.repository.PromotionRepository;
import com.jzargo.pricing.service.PromotionServiceImpl;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;

@SpringBootTest
@ActiveProfiles("test")
@EnableTestBinder
@Testcontainers
public class PromotionServiceIntegrationTest {

    @Autowired
    private PromotionServiceImpl promotionService;
    @Autowired
    private PromotionRepository promotionRepository;

    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    @BeforeAll
    public static void init() {
        container.start();
    }

    @AfterAll
    public static void tearDown() {
        container.stop();
    }

    @Test
    @Transactional
    public void test_add_discount_product_level_success(){

        ChainedPromotionAction action=
                new ChainedPromotionAction(
                        new FixedPromotionAction(new BigDecimal(100), new BigDecimal(100)),
                        new PercentagePromotionAction(new BigDecimal(10), new BigDecimal(100))
                );

        Long l = promotionService.addDiscount(
                new DiscountCreateAndUpdateDto(
                        action,
                        new TruePromotionCondition(),
                        1L,
                        1,
                        Instant.now().plusSeconds(36000),
                        new BigDecimal(1900),
                        PromotionType.PRODUCT_LEVEL
                ),
                1
        );

        Assertions.assertNotNull(l);

        Assertions.assertTrue(
                promotionRepository.existsById(l)
        );

        Promotion promotion = promotionRepository.findById(l)
                .orElseThrow();

        Assertions.assertEquals(promotion.getActions(), action);

        Assertions.assertNotNull(promotion.getProductPromotionTarget());

        Assertions.assertNull(promotion.getShopPromotionTarget());

        Assertions.assertNull(promotion.getCampaign());
    }

    @Test
    @Transactional
    public void test_add_discount_shop_level_success(){
        ChainedPromotionAction action=
                new ChainedPromotionAction(
                        new FixedPromotionAction(new BigDecimal(100), new BigDecimal(100)),
                        new PercentagePromotionAction(new BigDecimal(10), new BigDecimal(100))
                );

        Long l = promotionService.addDiscount(
                new DiscountCreateAndUpdateDto(
                        action,
                        new TruePromotionCondition(),
                        1L,
                        1,
                        Instant.now().plusSeconds(36000),
                        new BigDecimal(1900),
                        PromotionType.SHOP_LEVEL
                ),
                1
        );

        Assertions.assertNotNull(l);

        Assertions.assertTrue(
                promotionRepository.existsById(l)
        );

        Promotion promotion = promotionRepository.findById(l)
                .orElseThrow();

        Assertions.assertEquals(promotion.getActions(), action);

        Assertions.assertNotNull(promotion.getShopPromotionTarget());

        Assertions.assertNull(promotion.getCampaign());

        Assertions.assertNull(promotion.getProductPromotionTarget());
    }
}