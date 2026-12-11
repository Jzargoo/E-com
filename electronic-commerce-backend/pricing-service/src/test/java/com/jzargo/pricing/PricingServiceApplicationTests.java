package com.jzargo.pricing;

import com.jzargo.core.KafkaCustomHeaders;
import com.jzargo.core.command.createProductSaga.PricingCommand;
import com.jzargo.pricing.entity.BasePriceHistory;
import com.jzargo.pricing.repository.BasePriceHistoryRepository;
import com.jzargo.pricing.repository.MessageRepository;
import com.jzargo.pricing.service.BasePriceService;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ImportAutoConfiguration(
		exclude = {}
)
@ActiveProfiles("test")
@EnableTestBinder
class PricingServiceApplicationTests {

	@Autowired
	InputDestination input;

	@Autowired
	BasePriceHistoryRepository  basePriceHistoryRepository;

	@MockitoSpyBean
	MessageRepository messageRepository;

	@Test
	void contextLoads() {
		String messageId = UUID.randomUUID().toString();

		Message<PricingCommand> message = MessageBuilder.withPayload(
						new PricingCommand(1L, BigDecimal.TEN, 1)
				)
				.setHeader(KafkaCustomHeaders.IDEMPOTENCY_KEY, messageId)
				.build();

		input.send(message);

		Awaitility.await().untilAsserted(
				() -> verify(messageRepository).save(any())
		);

		Assertions.assertTrue(
				messageRepository.existsByMessageId(messageId)
		);

		List<BasePriceHistory> allByProductId = basePriceHistoryRepository.findAllByProductId(message.getPayload().getProductId());

		Assertions.assertEquals(
				1, allByProductId.size()
		);

		Assertions.assertEquals(
				BigDecimal.TEN.setScale(2, RoundingMode.UP), allByProductId.getFirst().getPrice()
		);
	}

}
