package com.officesupply.controller;

import com.officesupply.dto.RejectRequestDTO;
import com.officesupply.dto.SupplyRequestCreateDTO;
import com.officesupply.dto.SupplyRequestResponseDTO;
import com.officesupply.model.RequestStatus;
import com.officesupply.model.Role;
import com.officesupply.model.User;
import com.officesupply.service.SupplyRequestService;
import com.officesupply.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class SupplyRequestApiController {

    private final SupplyRequestService requestService;
    private final UserService userService;

    public SupplyRequestApiController(SupplyRequestService requestService, UserService userService) {
        this.requestService = requestService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<SupplyRequestResponseDTO> createRequest(
            @Valid @RequestBody SupplyRequestCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User employee = userService.getByUsername(userDetails.getUsername());
        SupplyRequestResponseDTO response = requestService.createRequest(dto, employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SupplyRequestResponseDTO>> getRequests(
            @RequestParam(required = false) RequestStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());

        if (user.getRole() == Role.ROLE_ADMIN) {
            return ResponseEntity.ok(requestService.getAllRequests(status));
        } else {
            if (status != null) {
                return ResponseEntity.ok(requestService.getRequestsByEmployeeAndStatus(user, status));
            }
            return ResponseEntity.ok(requestService.getRequestsByEmployee(user));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplyRequestResponseDTO> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getRequestById(id));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<SupplyRequestResponseDTO> approveRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.getByUsername(userDetails.getUsername());
        return ResponseEntity.ok(requestService.approveRequest(id, admin));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<SupplyRequestResponseDTO> rejectRequest(
            @PathVariable Long id,
            @RequestBody(required = false) RejectRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.getByUsername(userDetails.getUsername());
        return ResponseEntity.ok(requestService.rejectRequest(id, dto, admin));
    }

    @GetMapping("/history")
    public ResponseEntity<List<SupplyRequestResponseDTO>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        if (user.getRole() == Role.ROLE_ADMIN) {
            return ResponseEntity.ok(requestService.getAllRequests(null));
        }
        return ResponseEntity.ok(requestService.getRequestsByEmployee(user));
    }
}
