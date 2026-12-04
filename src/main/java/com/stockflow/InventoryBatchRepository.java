
package com.stockflow;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface InventoryBatchRepository
        extends JpaRepository<InventoryBatch, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM InventoryBatch b " +
           "WHERE b.productId = :productId " +
           "AND b.quantityRemaining > 0 " +
           "ORDER BY b.receivedAt ASC")
    List<InventoryBatch> findAvailableBatchesForUpdate(
            @Param("productId") Integer productId);
}
