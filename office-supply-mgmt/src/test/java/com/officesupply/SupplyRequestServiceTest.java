package com.officesupply;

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
import com.officesupply.service.SupplyRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SupplyRequestService Unit Tests")
class SupplyRequestServiceTest {

    @Mock private SupplyRequestRepository requestRepository;
    @Mock private InventoryItemRepository inventoryRepository;
    @Spy  private SupplyRequestFactory requestFactory = new SupplyRequestFactory();
    @Spy  private DTOFactory dtoFactory = new DTOFactory();

    @InjectMocks
    private SupplyRequestService service;

    private User employee;
    private User admin;
    private InventoryItem inventoryItem;
    private SupplyRequest pendingRequest;

    @BeforeEach
    void setUp() {
        employee = new User("john", "encoded", Role.ROLE_EMPLOYEE, "John Doe", "john@company.com");
        employee.setId(2L);
        employee.setCreatedAt(LocalDateTime.now());

        admin = new User("admin", "encoded", Role.ROLE_ADMIN, "Admin User", "admin@company.com");
        admin.setId(1L);
        admin.setCreatedAt(LocalDateTime.now());

        inventoryItem = new InventoryItem("Pens", "Blue pens", 100, 10);
        inventoryItem.setId(1L);
        inventoryItem.setCreatedAt(LocalDateTime.now());
        inventoryItem.setUpdatedAt(LocalDateTime.now());

        pendingRequest = new SupplyRequest();
        pendingRequest.setId(1L);
        pendingRequest.setEmployee(employee);
        pendingRequest.setItemName("Pens");
        pendingRequest.setQuantity(5);
        pendingRequest.setRemarks("Need for meeting");
        pendingRequest.setStatus(RequestStatus.PENDING);
        pendingRequest.setCreatedAt(LocalDateTime.now());
        pendingRequest.setUpdatedAt(LocalDateTime.now());
    }

    @Nested
    @DisplayName("createRequest")
    class CreateRequestTests {

        @Test
        @DisplayName("Should create request with PENDING status")
        void createRequest_valid_returnsPendingDTO() {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Notebooks", 10, "Workshop");
            SupplyRequest saved = new SupplyRequest();
            saved.setId(1L); saved.setEmployee(employee); saved.setItemName("Notebooks");
            saved.setQuantity(10); saved.setRemarks("Workshop");
            saved.setStatus(RequestStatus.PENDING);
            saved.setCreatedAt(LocalDateTime.now()); saved.setUpdatedAt(LocalDateTime.now());

            when(requestRepository.save(any(SupplyRequest.class))).thenReturn(saved);

            SupplyRequestResponseDTO result = service.createRequest(dto, employee);

            assertThat(result).isNotNull();
            assertThat(result.getItemName()).isEqualTo("Notebooks");
            assertThat(result.getStatus()).isEqualTo(RequestStatus.PENDING);
            verify(requestRepository).save(any(SupplyRequest.class));
        }

        @Test
        @DisplayName("Should create request without remarks")
        void createRequest_noRemarks_succeeds() {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Staplers", 2, null);
            SupplyRequest saved = new SupplyRequest();
            saved.setId(2L); saved.setEmployee(employee); saved.setItemName("Staplers");
            saved.setQuantity(2); saved.setStatus(RequestStatus.PENDING);
            saved.setCreatedAt(LocalDateTime.now()); saved.setUpdatedAt(LocalDateTime.now());

            when(requestRepository.save(any())).thenReturn(saved);

            SupplyRequestResponseDTO result = service.createRequest(dto, employee);
            assertThat(result.getRemarks()).isNull();
        }
    }

    @Nested
    @DisplayName("approveRequest")
    class ApproveRequestTests {

        @Test
        @DisplayName("Should approve and deduct stock")
        void approve_sufficientStock_deductsAndApproves() {
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
            when(inventoryRepository.findByItemNameIgnoreCase("Pens")).thenReturn(Optional.of(inventoryItem));
            when(requestRepository.save(any())).thenReturn(pendingRequest);
            when(inventoryRepository.save(any())).thenReturn(inventoryItem);

            service.approveRequest(1L, admin);

            ArgumentCaptor<InventoryItem> captor = ArgumentCaptor.forClass(InventoryItem.class);
            verify(inventoryRepository).save(captor.capture());
            assertThat(captor.getValue().getQuantity()).isEqualTo(95); // 100 - 5
        }

        @Test
        @DisplayName("Should approve when stock equals requested qty")
        void approve_exactStock_deductsToZero() {
            inventoryItem.setQuantity(5);
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
            when(inventoryRepository.findByItemNameIgnoreCase("Pens")).thenReturn(Optional.of(inventoryItem));
            when(requestRepository.save(any())).thenReturn(pendingRequest);
            when(inventoryRepository.save(any())).thenReturn(inventoryItem);

            service.approveRequest(1L, admin);

            ArgumentCaptor<InventoryItem> captor = ArgumentCaptor.forClass(InventoryItem.class);
            verify(inventoryRepository).save(captor.capture());
            assertThat(captor.getValue().getQuantity()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should throw InsufficientStockException when stock too low")
        void approve_insufficientStock_throws() {
            inventoryItem.setQuantity(3);
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
            when(inventoryRepository.findByItemNameIgnoreCase("Pens")).thenReturn(Optional.of(inventoryItem));

            assertThatThrownBy(() -> service.approveRequest(1L, admin))
                    .isInstanceOf(InsufficientStockException.class);
            verify(requestRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when request not found")
        void approve_requestNotFound_throws() {
            when(requestRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.approveRequest(999L, admin))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Should throw InvalidRequestStateException when already approved")
        void approve_alreadyApproved_throws() {
            pendingRequest.setStatus(RequestStatus.APPROVED);
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));

            assertThatThrownBy(() -> service.approveRequest(1L, admin))
                    .isInstanceOf(InvalidRequestStateException.class);
        }

        @Test
        @DisplayName("Should throw InvalidRequestStateException when already rejected")
        void approve_alreadyRejected_throws() {
            pendingRequest.setStatus(RequestStatus.REJECTED);
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));

            assertThatThrownBy(() -> service.approveRequest(1L, admin))
                    .isInstanceOf(InvalidRequestStateException.class);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when inventory item not found")
        void approve_inventoryNotFound_throws() {
            pendingRequest.setItemName("NonExistent");
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
            when(inventoryRepository.findByItemNameIgnoreCase("NonExistent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.approveRequest(1L, admin))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("rejectRequest")
    class RejectRequestTests {

        @Test
        @DisplayName("Should reject with reason")
        void reject_withReason_setsRejected() {
            RejectRequestDTO dto = new RejectRequestDTO("Out of budget");
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
            when(requestRepository.save(any())).thenReturn(pendingRequest);

            service.rejectRequest(1L, dto, admin);

            ArgumentCaptor<SupplyRequest> captor = ArgumentCaptor.forClass(SupplyRequest.class);
            verify(requestRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(RequestStatus.REJECTED);
            assertThat(captor.getValue().getRejectionReason()).isEqualTo("Out of budget");
            assertThat(captor.getValue().getProcessedBy()).isEqualTo(admin);
        }

        @Test
        @DisplayName("Should reject without reason")
        void reject_withoutReason_setsRejected() {
            RejectRequestDTO dto = new RejectRequestDTO();
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
            when(requestRepository.save(any())).thenReturn(pendingRequest);

            service.rejectRequest(1L, dto, admin);

            ArgumentCaptor<SupplyRequest> captor = ArgumentCaptor.forClass(SupplyRequest.class);
            verify(requestRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(RequestStatus.REJECTED);
            assertThat(captor.getValue().getRejectionReason()).isNull();
        }

        @Test
        @DisplayName("Should throw when rejecting already approved")
        void reject_alreadyApproved_throws() {
            pendingRequest.setStatus(RequestStatus.APPROVED);
            when(requestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));

            assertThatThrownBy(() -> service.rejectRequest(1L, new RejectRequestDTO(), admin))
                    .isInstanceOf(InvalidRequestStateException.class);
        }

        @Test
        @DisplayName("Should throw when request not found")
        void reject_notFound_throws() {
            when(requestRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.rejectRequest(999L, new RejectRequestDTO(), admin))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllRequests")
    class GetAllRequestsTests {

        @Test
        @DisplayName("Should return all requests when no filter")
        void getAll_noFilter_returnsAll() {
            when(requestRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(pendingRequest));

            List<SupplyRequestResponseDTO> result = service.getAllRequests(null);
            assertThat(result).hasSize(1);
            verify(requestRepository).findAllByOrderByCreatedAtDesc();
        }

        @Test
        @DisplayName("Should filter by PENDING status")
        void getAll_pendingFilter_returnsFiltered() {
            when(requestRepository.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING))
                    .thenReturn(List.of(pendingRequest));

            List<SupplyRequestResponseDTO> result = service.getAllRequests(RequestStatus.PENDING);
            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("getRequestsByEmployee")
    class GetByEmployeeTests {

        @Test
        @DisplayName("Should return employee requests")
        void getByEmployee_returnsOwnRequests() {
            when(requestRepository.findByEmployeeOrderByCreatedAtDesc(employee))
                    .thenReturn(List.of(pendingRequest));

            List<SupplyRequestResponseDTO> result = service.getRequestsByEmployee(employee);
            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("Should return empty list for employee with no requests")
        void getByEmployee_noRequests_returnsEmpty() {
            when(requestRepository.findByEmployeeOrderByCreatedAtDesc(employee))
                    .thenReturn(Collections.emptyList());

            List<SupplyRequestResponseDTO> result = service.getRequestsByEmployee(employee);
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("countByStatus")
    class CountTests {

        @Test void pendingCount() {
            when(requestRepository.countByStatus(RequestStatus.PENDING)).thenReturn(5L);
            assertThat(service.countByStatus(RequestStatus.PENDING)).isEqualTo(5L);
        }

        @Test void zeroCount() {
            when(requestRepository.countByStatus(RequestStatus.REJECTED)).thenReturn(0L);
            assertThat(service.countByStatus(RequestStatus.REJECTED)).isEqualTo(0L);
        }
    }
}
