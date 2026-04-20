package com.officesupply.repository;

import com.officesupply.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByItemNameIgnoreCase(String itemName);
    List<InventoryItem> findAllByOrderByItemNameAsc();
    List<InventoryItem> findByQuantityLessThanEqual(Integer threshold);
}
