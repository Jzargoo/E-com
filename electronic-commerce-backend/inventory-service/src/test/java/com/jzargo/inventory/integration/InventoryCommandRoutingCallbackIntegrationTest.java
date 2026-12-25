package com.jzargo.inventory.integration;

import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.CompensateInventoryCommand;
import com.jzargo.core.command.createProductSaga.InventoryCommand;
import com.jzargo.inventory.service.InventoryService;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ActiveProfiles("test")
@SpringBootTest
@EnableTestBinder
public class InventoryCommandRoutingCallbackIntegrationTest {

    @MockitoBean
    private Consumer<Message<InventoryCommand>>  processInventoryCommand;

    @MockitoBean
    private Consumer<Message<CompensateInventoryCommand>>  processCompensationInventoryCommand;

    @MockitoBean
    private Consumer<Message<?>> processUnknownCommand;



    @Autowired
    InputDestination inputDestination;

    @MockitoBean
    private InventoryService inventoryService;

    @Test
    @SuppressWarnings("unchecked")
    public void sendInventoryCommand_success() {
        String messageId = UUID.randomUUID().toString();

        var productId = 1L;
        var shopId = 2;

        inputDestination.send(
                MessageBuilder.withPayload(new InventoryCommand(productId, shopId))
                        .setHeader(StreamCustomHeaders.SAGA_ID_KEY, 1L)
                        .setHeader(StreamCustomHeaders.CLASSID_KEY, InventoryCommand.class.getName().getBytes())
                        .setHeader(StreamCustomHeaders.IDEMPOTENCY_KEY, messageId.getBytes())
                        .build()
        );

        Awaitility.await().atMost(30, TimeUnit.SECONDS)
                .untilAsserted(
                        () -> verify(
                                processInventoryCommand
                        ).accept(any())
                );

        verify(
                processInventoryCommand, times(1)
        ).accept(
                argThat(
                        message -> {

                            byte[] messageBytes = (byte[]) message.getHeaders()
                                    .get(StreamCustomHeaders.IDEMPOTENCY_KEY);

                            assertArrayEquals(messageId.getBytes(), messageBytes);

                            assertEquals(productId, message.getPayload().getProductId());
                            assertEquals(shopId, message.getPayload().getShopId());

                            return true;
                        }
                )
        );
    }

    @Test
    public void sendCompensationInventoryCommand_whenHeaders_and_payload(){
        String messageId = UUID.randomUUID().toString();

        var productId = 1L;
        var shopId = 2;

        inputDestination.send(
                MessageBuilder.withPayload(new CompensateInventoryCommand(productId, shopId))
                        .setHeader(StreamCustomHeaders.SAGA_ID_KEY, 1L)
                        .setHeader(StreamCustomHeaders.CLASSID_KEY, CompensateInventoryCommand.class.getName().getBytes())
                        .setHeader(StreamCustomHeaders.IDEMPOTENCY_KEY, messageId.getBytes())
                        .build()
        );

        Awaitility.await().atMost(30, TimeUnit.SECONDS)
                .untilAsserted(
                        () -> verify(
                                processCompensationInventoryCommand
                        ).accept(any())
                );

        verify(
                processCompensationInventoryCommand, times(1)
        ).accept(
                argThat(
                        message -> {

                            byte[] messageBytes = (byte[]) message.getHeaders()
                                    .get(StreamCustomHeaders.IDEMPOTENCY_KEY);

                            assertArrayEquals(messageId.getBytes(), messageBytes);

                            assertEquals(productId, message.getPayload().getProductId());
                            assertEquals(shopId, message.getPayload().getShopId());

                            return true;
                        }
                )
        );
    }

    @Test
    public void sendUnknownCommand_whenHeaders_and_payload(){
        String messageId = UUID.randomUUID().toString();

        inputDestination.send(
                MessageBuilder.withPayload("hello")
                        .setHeader(StreamCustomHeaders.SAGA_ID_KEY, 1L)
                        .setHeader(StreamCustomHeaders.CLASSID_KEY, String.class.getName().getBytes())
                        .setHeader(StreamCustomHeaders.IDEMPOTENCY_KEY, messageId.getBytes())
                        .build()
        );

        Awaitility.await().atMost(30, TimeUnit.SECONDS)
                .untilAsserted(
                        () -> verify(
                                processUnknownCommand
                        ).accept(any())
                );

        verify(
                processUnknownCommand, times(1)
        ).accept(
                argThat(
                        message -> {

                            byte[] messageBytes = (byte[]) message.getHeaders()
                                    .get(StreamCustomHeaders.IDEMPOTENCY_KEY);

                            assertArrayEquals(messageId.getBytes(), messageBytes);

                            return true;
                        }
                )
        );

    }
}
