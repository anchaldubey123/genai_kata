package com.officesupply.factory;

import com.officesupply.dto.InventoryItemDTO;
import com.officesupply.dto.SupplyRequestResponseDTO;
import com.officesupply.dto.UserDTO;
import com.officesupply.model.InventoryItem;
import com.officesupply.model.SupplyRequest;
import com.officesupply.model.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DTOFactory {

    public SupplyRequestResponseDTO toResponseDTO(SupplyRequest request) {
        SupplyRequestResponseDTO dto = new SupplyRequestResponseDTO();
        dto.setId(request.getId());
        dto.setEmployeeName(request.getEmployee().getFullName());
        dto.setEmployeeUsername(request.getEmployee().getUsername());
        dto.setItemName(request.getItemName());
        dto.setQuantity(request.getQuantity());
        dto.setRemarks(request.getRemarks());
        dto.setStatus(request.getStatus());
        dto.setRejectionReason(request.getRejectionReason());
        dto.setProcessedByName(request.getProcessedBy() != null ? request.getProcessedBy().getFullName() : null);
        dto.setCreatedAt(request.getCreatedAt());
        dto.setUpdatedAt(request.getUpdatedAt());
        return dto;
    }

    public List<SupplyRequestResponseDTO> toResponseDTOList(List<SupplyRequest> requests) {
        return requests.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    public InventoryItemDTO toInventoryDTO(InventoryItem item) {
        InventoryItemDTO dto = new InventoryItemDTO();
        dto.setId(item.getId());
        dto.setItemName(item.getItemName());
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setReorderLevel(item.getReorderLevel());
        dto.setLowStock(item.isLowStock());
        dto.setUpdatedAt(item.getUpdatedAt());
        return dto;
    }

    public List<InventoryItemDTO> toInventoryDTOList(List<InventoryItem> items) {
        return items.stream().map(this::toInventoryDTO).collect(Collectors.toList());
    }

    public UserDTO toUserDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
