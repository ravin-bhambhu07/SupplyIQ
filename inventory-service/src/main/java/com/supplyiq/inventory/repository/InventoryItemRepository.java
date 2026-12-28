package com.supplyiq.inventory.repository;

import com.supplyiq.inventory.entity.InventoryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    Optional<InventoryItem> findBySku(String sku);

    // Pessimistic lock: SELECT ... ORDER BY sku FOR UPDATE.
    // Other transactions that want the same rows wait until this transaction commits,
    // so two orders can never both take the last unit.
    // ORDER BY sku = every transaction locks rows in the same order -> no deadlock
    // (A locks LAPTOP then MOUSE, B also locks LAPTOP then MOUSE, never the reverse).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItem i where i.sku in :skus order by i.sku")
    List<InventoryItem> findAllBySkuForUpdate(@Param("skus") Collection<String> skus);
}
