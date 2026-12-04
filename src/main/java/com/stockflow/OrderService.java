package com.stockflow;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final StockMovementRepository stockMovementRepository;

    public OrderService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            CustomerOrderRepository customerOrderRepository,
            OrderItemRepository orderItemRepository,
            InventoryBatchRepository inventoryBatchRepository,
            StockMovementRepository stockMovementRepository) {

        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.orderItemRepository = orderItemRepository;
        this.inventoryBatchRepository = inventoryBatchRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public CustomerOrder createOrder(Integer customerId, Integer productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }

        if (!customerRepository.existsById(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Customer not found");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        List<InventoryBatch> batches =
                inventoryBatchRepository.findAvailableBatchesForUpdate(productId);

        int availableStock = batches.stream()
                .mapToInt(InventoryBatch::getQuantityRemaining)
                .sum();

        if (availableStock < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Insufficient stock available");
        }

        CustomerOrder order = new CustomerOrder();
        order.setCustomerId(customerId);
        order.setOrderStatus("PLACED");
        order = customerOrderRepository.save(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getOrderId());
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setSellingPrice(product.getUnitPrice());
        orderItemRepository.save(item);

        int remainingToDeduct = quantity;

        for (InventoryBatch batch : batches) {

            if (remainingToDeduct == 0) {
                break;
            }

            int deducted = Math.min(
                    remainingToDeduct, batch.getQuantityRemaining());

            batch.setQuantityRemaining(
                    batch.getQuantityRemaining() - deducted);

            inventoryBatchRepository.save(batch);

            StockMovement movement = new StockMovement();
            movement.setProductId(productId);
            movement.setBatchId(batch.getBatchId());
            movement.setMovementType("OUT");
            movement.setQuantity(deducted);
            movement.setFromLocationId(batch.getLocationId());
            movement.setToLocationId(null);
            movement.setNotes("Customer order #" + order.getOrderId());

            stockMovementRepository.save(movement);

            remainingToDeduct -= deducted;
        }

        return order;
    }
}