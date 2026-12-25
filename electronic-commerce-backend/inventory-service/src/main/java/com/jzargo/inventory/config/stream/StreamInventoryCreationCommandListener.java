package com.jzargo.inventory.config.stream;

import com.jzargo.core.StreamCustomHeaders;
import com.jzargo.core.command.createProductSaga.CompensateInventoryCommand;
import com.jzargo.core.command.createProductSaga.InventoryCommand;
import com.jzargo.inventory.GlobalLogger;
import com.jzargo.inventory.exception.InventoryAlreadyExistException;
import com.jzargo.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
public class StreamInventoryCreationCommandListener {

    private final InventoryService inventoryService;

    @Bean
    public Consumer<Message<InventoryCommand>> processInventoryCommand(){
        return message -> {

            InventoryCommand command = message.getPayload();

            var bytes = message.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY, byte[].class);

            if (bytes == null) {
                return;
            }

            try {

                inventoryService.createInventory(command.getProductId(), command.getShopId(), new String(bytes));

            } catch (InventoryAlreadyExistException e) {
                GlobalLogger.logInventoryDuplicate(command.getProductId());
            }

        };
    }

    @Bean
    public Consumer<Message<CompensateInventoryCommand>> processCompensationInventoryCommand(){
        return message -> {

            CompensateInventoryCommand command = message.getPayload();

            var bytes = message.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY, byte[].class);

            if (bytes == null) {
                return;
            }

            inventoryService.deleteInventory(command.getProductId(), command.getShopId(), new String(bytes));
        };
    }

    @Bean
    public Consumer<Message<?>> processUnknownCommand(){
        return message -> {

            byte[] messageBytes = message.getHeaders().get(StreamCustomHeaders.IDEMPOTENCY_KEY, byte[].class);

            if (messageBytes == null) {
                return;
            }

            GlobalLogger.logUnknownMessage(new String(messageBytes));
        };

    }
}