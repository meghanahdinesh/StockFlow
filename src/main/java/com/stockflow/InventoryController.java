
package com.stockflow;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryBatchRepository inventoryRepository;

    public InventoryController(
            InventoryBatchRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping
    public List<InventoryBatch> getAllStock() {
        return inventoryRepository.findAll();
    }

    @PostMapping("/receive")
    public InventoryBatch receiveStock(
            @RequestBody InventoryBatch batch) {

        if (batch.getProductId() == null ||
            batch.getLocationId() == null ||
            batch.getQuantityReceived() == null ||
            batch.getUnitCost() == null ||
            batch.getQuantityReceived() <= 0 ||
            batch.getUnitCost().signum() <= 0) {
            throw new IllegalArgumentException(
                "Enter valid product, location, quantity and cost");
        }

        batch.setQuantityRemaining(batch.getQuantityReceived());

        return inventoryRepository.save(batch);
    }
}

