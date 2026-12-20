package com.jzargo.pricing.integrationTests;

import com.jzargo.core.KafkaCustomHeaders;
import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.entity.ProductInfo;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.MessageRepository;
import com.jzargo.pricing.repository.ProductInfoRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@EnableTestBinder
@Testcontainers
public class PricingListenerIntegrationTest {

	@Autowired
	InputDestination input;

	@Container
	static PostgreSQLContainer container = new PostgreSQLContainer("postgres:16");

	@Autowired
	ProductInfoRepository productInfoRepository;
	@MockitoSpyBean
	MessageRepository messageRepository;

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
	void test_pricing() {
		String messageId = UUID.randomUUID().toString();

		Message<PricingCommand> message = MessageBuilder.withPayload(
						new PricingCommand(1L, BigDecimal.TEN, 1)
				)
				.setHeader(KafkaCustomHeaders.IDEMPOTENCY_KEY, messageId.getBytes())
				.build();

		input.send(message);

		Awaitility.await().untilAsserted(
				() -> verify(messageRepository).save(any())
		);

		Assertions.assertTrue(
				messageRepository.existsByMessageId(messageId)
		);

		List<BasePriceHistory> allByProductId = productInfoRepository
				.findByProductId(message.getPayload().getProductId())
				.stream()
				.flatMap(info -> info.getBasePriceHistory().stream())
				.toList();

		Assertions.assertEquals(
				1, allByProductId.size()
		);

		Assertions.assertEquals(
				BigDecimal.TEN.setScale(2, RoundingMode.UP), allByProductId.getFirst().getPrice()
		);
	}

}