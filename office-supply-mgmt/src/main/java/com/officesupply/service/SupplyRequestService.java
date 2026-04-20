package com.officesupply.service;

import com.officesupply.dto.RejectRequestDTO;
import com.officesupply.dto.SupplyRequestCreateDTO;
import com.officesupply.dto.SupplyRequestResponseDTO;
import com.officesupply.exception.InsufficientStockException;
import com.officesupply.exception.InvalidRequestStateException;
import com.officesupply.exception.ResourceNotFoundException;
import com.officesupply.factory.DTOFactory;
import com.officesupply.factory.SupplyRequestFactory;
import com.officesupply.model.*;
import com.officesupply.repository.InventoryItemRepository;
import com.officesupply.repository.SupplyRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplyRequestService {

    private static final Logger log = LoggerFactory.getLogger(SupplyRequestService.class);

    private final SupplyRequestRepository requestRepository;
    private final InventoryItemRepository inventoryRepository;
    private final SupplyRequestFactory requestFactory;
    private final DTOFactory dtoFactory;

    public SupplyRequestService(SupplyRequestRepository requestRepository,
                                 InventoryItemRepository inventoryRepository,
                                 SupplyRequestFactory requestFactory,
                                 DTOFactory dtoFactory) {
        this.requestRepository = requestRepository;
        this.inventoryRepository = inventoryRepository;
        this.requestFactory = requestFactory;
        this.dtoFactory = dtoFactory;
    }

    @Transactional
    public SupplyRequestResponseDTO createRequest(SupplyRequestCreateDTO dto, User employee) {
        log.info("Creating supply request: item={}, qty={}, employee={}", dto.getItemName(), dto.getQuantity(), employee.getUsername());
        SupplyRequest request = requestFactory.createFromDTO(dto, employee);
        SupplyRequest saved = requestRepository.save(request);
        return dtoFactory.toResponseDTO(saved);
    }

    public List<SupplyRequestResponseDTO> getRequestsByEmployee(User employee) {
        List<SupplyRequest> requests = requestRepository.findByEmployeeOrderByCreatedAtDesc(employee);
        return dtoFactory.toResponseDTOList(requests);
    }

    public List<SupplyRequestResponseDTO> getRequestsByEmployeeAndStatus(User employee, RequestStatus status) {
        List<SupplyRequest> requests = requestRepository.findByEmployeeAndStatusOrderByCreatedAtDesc(employee, status);
        return dtoFactory.toResponseDTOList(requests);
    }

    public List<SupplyRequestResponseDTO> getAllRequests(RequestStatus status) {
        List<SupplyRequest> requests;
        if (status != null) {
            requests = requestRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            requests = requestRepository.findAllByOrderByCreatedAtDesc();
        }
        return dtoFactory.toResponseDTOList(requests);
    }

    public SupplyRequestResponseDTO getRequestById(Long id) {
        SupplyRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supply request not found with id: " + id));
        return dtoFactory.toResponseDTO(request);
    }

    @Transactional
    public SupplyRequestResponseDTO approveRequest(Long requestId, User admin) {
        log.info("Admin {} approving request {}", admin.getUsername(), requestId);

        SupplyRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Supply request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException("Request is not in PENDING state. Current status: " + request.getStatus());
        }

        InventoryItem item = inventoryRepository.findByItemNameIgnoreCase(request.getItemName())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + request.getItemName()));

        if (item.getQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(item.getItemName(), item.getQuantity(), request.getQuantity());
        }

        // Deduct stock
        item.setQuantity(item.getQuantity() - request.getQuantity());
        inventoryRepository.save(item);

        // Update request
        request.setStatus(RequestStatus.APPROVED);
        request.setProcessedBy(admin);
        SupplyRequest saved = requestRepository.save(request);

        log.info("Request {} approved. Inventory '{}' reduced by {}. New stock: {}",
                requestId, item.getItemName(), request.getQuantity(), item.getQuantity());

        return dtoFactory.toResponseDTO(saved);
    }

    @Transactional
    public SupplyRequestResponseDTO rejectRequest(Long requestId, RejectRequestDTO dto, User admin) {
        log.info("Admin {} rejecting request {}", admin.getUsername(), requestId);

        SupplyRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Supply request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException("Request is not in PENDING state. Current status: " + request.getStatus());
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(dto != null ? dto.getRejectionReason() : null);
        request.setProcessedBy(admin);
        SupplyRequest saved = requestRepository.save(request);

        log.info("Request {} rejected. Reason: {}", requestId, request.getRejectionReason());

        return dtoFactory.toResponseDTO(saved);
    }

    public long countByStatus(RequestStatus status) {
        return requestRepository.countByStatus(status);
    }

    public long countByEmployee(User employee) {
        return requestRepository.countByEmployee(employee);
    }

    public long countByEmployeeAndStatus(User employee, RequestStatus status) {
        return requestRepository.countByEmployeeAndStatus(employee, status);
    }
}
