package com.jzargo.inventory.e2e;

import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.CompensateInventoryCommand;
import com.jzargo.core.command.createProductSaga.InventoryCommand;
import com.jzargo.inventory.entity.Inventory;
import com.jzargo.inventory.entity.InventoryStatus;
import com.jzargo.inventory.entity.Status;
import com.jzargo.inventory.repository.InventoryRepository;
import com.jzargo.inventory.repository.MessageRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
@EnableTestBinder
public class InventoryCommandListenerE2ETest {

    @Autowired
    InputDestination  inputDestination;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    @Transactional
    public void test_processInventoryCommand_success(){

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

        Assertions.assertTrue(
                messageRepository.existsById(messageId)
        );

        Inventory inventory = inventoryRepository.findByProductIdAndShopId(productId, shopId).orElse(null);

        Assertions.assertNotNull(inventory);

        Assertions.assertEquals(productId, inventory.getProductId());
        Assertions.assertEquals(shopId, inventory.getShopId());

        Assertions.assertEquals(Status.PENDING, inventory.getStatus());
        Assertions.assertEquals(InventoryStatus.DEPLETED, inventory.getInventoryStatus());
    }

    @Test
    @Transactional
    public void test_processCompensationInventoryCommand_success(){

        String messageId = UUID.randomUUID().toString();

        var productId = 1L;
        var shopId = 2;

        inventoryRepository.save(
                Inventory.builder()
                        .productId(productId)
                        .shopId(shopId)
                        .updatedAt(Instant.now())
                        .build()
        );

        inputDestination.send(
                MessageBuilder.withPayload(new CompensateInventoryCommand(productId, shopId))
                        .setHeader(StreamCustomHeaders.SAGA_ID_KEY, 1L)
                        .setHeader(StreamCustomHeaders.CLASSID_KEY, CompensateInventoryCommand.class.getName().getBytes())
                        .setHeader(StreamCustomHeaders.IDEMPOTENCY_KEY, messageId.getBytes())
                        .build()
        );

        Assertions.assertTrue(
                messageRepository.existsById(messageId)
        );

        Assertions.assertFalse(
                inventoryRepository.existsByProductIdAndShopId(productId, shopId)
        );
    }

}