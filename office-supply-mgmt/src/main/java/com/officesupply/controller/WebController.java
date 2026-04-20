package com.officesupply.controller;

import com.officesupply.model.RequestStatus;
import com.officesupply.model.User;
import com.officesupply.service.InventoryService;
import com.officesupply.service.SupplyRequestService;
import com.officesupply.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    private final SupplyRequestService requestService;
    private final InventoryService inventoryService;
    private final UserService userService;

    public WebController(SupplyRequestService requestService, InventoryService inventoryService, UserService userService) {
        this.requestService = requestService;
        this.inventoryService = inventoryService;
        this.userService = userService;
    }

    // ── Admin Pages ──

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("pendingCount", requestService.countByStatus(RequestStatus.PENDING));
        model.addAttribute("approvedCount", requestService.countByStatus(RequestStatus.APPROVED));
        model.addAttribute("rejectedCount", requestService.countByStatus(RequestStatus.REJECTED));
        model.addAttribute("totalInventory", inventoryService.getTotalItemCount());
        model.addAttribute("lowStockCount", inventoryService.getLowStockCount());
        return "admin/dashboard";
    }

    @GetMapping("/admin/inventory")
    public String adminInventory(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("items", inventoryService.getAllItems());
        return "admin/inventory";
    }

    @GetMapping("/admin/requests")
    public String adminRequests(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("requests", requestService.getAllRequests(null));
        model.addAttribute("pendingRequests", requestService.getAllRequests(RequestStatus.PENDING));
        return "admin/requests";
    }

    // ── Employee Pages ──

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("totalRequests", requestService.countByEmployee(user));
        model.addAttribute("pendingCount", requestService.countByEmployeeAndStatus(user, RequestStatus.PENDING));
        model.addAttribute("approvedCount", requestService.countByEmployeeAndStatus(user, RequestStatus.APPROVED));
        model.addAttribute("rejectedCount", requestService.countByEmployeeAndStatus(user, RequestStatus.REJECTED));
        return "employee/dashboard";
    }

    @GetMapping("/employee/requests/new")
    public String newRequestForm(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        return "employee/request-form";
    }

    @GetMapping("/employee/requests")
    public String myRequests(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("requests", requestService.getRequestsByEmployee(user));
        return "employee/my-requests";
    }
}
