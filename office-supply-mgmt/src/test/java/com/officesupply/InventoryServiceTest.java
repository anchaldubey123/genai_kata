package com.officesupply;

import com.officesupply.dto.InventoryItemDTO;
import com.officesupply.factory.DTOFactory;
import com.officesupply.model.InventoryItem;
import com.officesupply.repository.InventoryItemRepository;
import com.officesupply.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService Unit Tests")
class InventoryServiceTest {

    @Mock private InventoryItemRepository inventoryRepository;
    @Spy  private DTOFactory dtoFactory = new DTOFactory();

    @InjectMocks
    private InventoryService service;

    private InventoryItem pens, notebooks, staplers;

    @BeforeEach
    void setUp() {
        pens = new InventoryItem("Pens", "Blue pens", 100, 50);
        pens.setId(1L); pens.setCreatedAt(LocalDateTime.now()); pens.setUpdatedAt(LocalDateTime.now());

        notebooks = new InventoryItem("Notebooks", "A4 notebooks", 50, 30);
        notebooks.setId(2L); notebooks.setCreatedAt(LocalDateTime.now()); notebooks.setUpdatedAt(LocalDateTime.now());

        staplers = new InventoryItem("Staplers", "Desktop staplers", 8, 15);
        staplers.setId(3L); staplers.setCreatedAt(LocalDateTime.now()); staplers.setUpdatedAt(LocalDateTime.now());
    }

    @Nested @DisplayName("getAllItems")
    class GetAllItemsTests {

        @Test @DisplayName("Returns sorted list")
        void getAllItems_returnsSorted() {
            when(inventoryRepository.findAllByOrderByItemNameAsc()).thenReturn(List.of(notebooks, pens, staplers));
            List<InventoryItemDTO> result = service.getAllItems();
            assertThat(result).hasSize(3);
            assertThat(result.get(0).getItemName()).isEqualTo("Notebooks");
        }

        @Test @DisplayName("Returns empty when no items")
        void getAllItems_empty() {
            when(inventoryRepository.findAllByOrderByItemNameAsc()).thenReturn(Collections.emptyList());
            assertThat(service.getAllItems()).isEmpty();
        }
    }

    @Nested @DisplayName("getItemById")
    class GetItemByIdTests {

        @Test @DisplayName("Returns item when found")
        void getById_found() {
            when(inventoryRepository.findById(1L)).thenReturn(Optional.of(pens));
            Optional<InventoryItemDTO> result = service.getItemById(1L);
            assertThat(result).isPresent();
            assertThat(result.get().getItemName()).isEqualTo("Pens");
        }

        @Test @DisplayName("Returns empty when not found")
        void getById_notFound() {
            when(inventoryRepository.findById(999L)).thenReturn(Optional.empty());
            assertThat(service.getItemById(999L)).isEmpty();
        }
    }

    @Nested @DisplayName("getLowStockCount")
    class LowStockTests {

        @Test @DisplayName("Counts items at or below reorder level")
        void lowStock_countsCorrectly() {
            when(inventoryRepository.findAll()).thenReturn(List.of(pens, notebooks, staplers));
            // staplers: qty(8) <= reorder(15) = LOW
            assertThat(service.getLowStockCount()).isEqualTo(1L);
        }

        @Test @DisplayName("Returns zero when none are low")
        void lowStock_nonelow() {
            when(inventoryRepository.findAll()).thenReturn(List.of(pens));
            assertThat(service.getLowStockCount()).isEqualTo(0L);
        }

        @Test @DisplayName("Counts item when qty equals reorder level")
        void lowStock_equalBoundary() {
            InventoryItem exact = new InventoryItem("Exact", null, 10, 10);
            exact.setId(10L); exact.setCreatedAt(LocalDateTime.now()); exact.setUpdatedAt(LocalDateTime.now());
            when(inventoryRepository.findAll()).thenReturn(List.of(exact));
            assertThat(service.getLowStockCount()).isEqualTo(1L);
        }

        @Test @DisplayName("Returns zero for empty inventory")
        void lowStock_empty() {
            when(inventoryRepository.findAll()).thenReturn(Collections.emptyList());
            assertThat(service.getLowStockCount()).isEqualTo(0L);
        }
    }
}
