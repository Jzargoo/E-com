package com.jzargo.inventory.service;

import com.jzargo.inventory.GlobalLogger;
import com.jzargo.inventory.dto.ChangeStockDto;
import com.jzargo.inventory.entity.Message;
import com.jzargo.inventory.entity.MessageType;
import com.jzargo.inventory.entity.Status;
import com.jzargo.inventory.exception.InventoryAlreadyExistException;
import com.jzargo.inventory.exception.InventoryHasReservationException;
import com.jzargo.inventory.exception.InventoryNotFoundException;
import com.jzargo.inventory.repository.InventoryRepository;
import com.jzargo.inventory.entity.Inventory;
import com.jzargo.inventory.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService{

    private final InventoryRepository inventoryRepository;
    private final MessageRepository messageRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository, MessageRepository messageRepository) {
        this.inventoryRepository = inventoryRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public void createInventory(Long productId, Integer shopId, String messageId) throws InventoryAlreadyExistException {

        if (
                inventoryRepository.existsByProductIdAndShopId(productId, shopId)
        ) {
            throw new InventoryAlreadyExistException();
        }

        if (
                messageRepository.existsById(messageId)
        ) {
            GlobalLogger.logRepeatedMessage(messageId);
            return;
        }

        Inventory inventory = Inventory.builder()
                .productId(productId)
                .shopId(shopId)
                .build();

        inventoryRepository.save(inventory);

        messageRepository.save(
                new Message(
                      messageId,
                      MessageType.COMMAND,
                      LocalDateTime.now()
                )
        );
    }

    @Override
    @Transactional
    public ChangeStockDto addStock(ChangeStockDto request, Integer shopId) throws InventoryNotFoundException {

        Inventory inventory = inventoryRepository
                .findByProductIdAndShopIdAndStatus(request.getProductId(), shopId, Status.ACTIVE)
                .orElseThrow(
                        () -> new InventoryNotFoundException(
                                "Inventory not found with id: " + request.getProductId())
                );

        inventory.addQuantity(
                request.getQuantity()
        );

        request.setQuantity(
                inventory.getQuantity()
        );

        inventoryRepository.save(inventory);

        return request;

    }

    @Override
    @Transactional
    public ChangeStockDto removeStock(ChangeStockDto request, Integer shopId) throws InventoryNotFoundException {

        Inventory inventory = inventoryRepository
                .findByProductIdAndShopIdAndStatus(request.getProductId(), shopId, Status.ACTIVE)
                .orElseThrow(
                        () -> new InventoryNotFoundException(
                                "Inventory not found with id: " + request.getProductId())
                );

        inventory.removeQuantity(
                request.getQuantity()
        );

        request.setQuantity(
                inventory.getQuantity()
        );

        inventoryRepository.save(inventory);

        return request;
    }

    @Override
    @Transactional
    public void deleteInventory(Long productId, Integer shopId, String messageId) {

        if (
                messageRepository.existsById(messageId)
        ) {
            GlobalLogger.logRepeatedMessage(messageId);
            return;
        }

        inventoryRepository.deleteById(productId);

        messageRepository.save(
                new Message(
                        messageId,
                        MessageType.COMMAND,
                        LocalDateTime.now()
                )
        );

    }

}