package com.officesupply.service;

import com.officesupply.dto.InventoryItemDTO;
import com.officesupply.factory.DTOFactory;
import com.officesupply.model.InventoryItem;
import com.officesupply.repository.InventoryItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryRepository;
    private final DTOFactory dtoFactory;

    public InventoryService(InventoryItemRepository inventoryRepository, DTOFactory dtoFactory) {
        this.inventoryRepository = inventoryRepository;
        this.dtoFactory = dtoFactory;
    }

    public List<InventoryItemDTO> getAllItems() {
        List<InventoryItem> items = inventoryRepository.findAllByOrderByItemNameAsc();
        return dtoFactory.toInventoryDTOList(items);
    }

    public Optional<InventoryItemDTO> getItemById(Long id) {
        return inventoryRepository.findById(id).map(dtoFactory::toInventoryDTO);
    }

    public long getLowStockCount() {
        return inventoryRepository.findAll().stream()
                .filter(InventoryItem::isLowStock)
                .count();
    }

    public long getTotalItemCount() {
        return inventoryRepository.count();
    }
}
