package com.user.management.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demonstration endpoints that show role-based access in action.
 *
 * /api/admin/**   → ADMIN only
 * /api/owner/**   → ADMIN or OWNER
 * /api/tenant/**  → ADMIN, OWNER, or TENANT
 */
@RestController
public class RoleAccessController {

    // ---- ADMIN zone ----
    @GetMapping("/api/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> adminDashboard() {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to the Admin Dashboard",
                "access",  "ADMIN only"
        ));
    }

    @GetMapping("/api/admin/users/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> adminUserSummary() {
        return ResponseEntity.ok(Map.of(
                "message", "User summary – only admins can see this",
                "access",  "ADMIN only"
        ));
    }

    // ---- OWNER zone ----
    @GetMapping("/api/owner/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public ResponseEntity<Map<String, String>> ownerDashboard() {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to the Owner Dashboard",
                "access",  "ADMIN or OWNER"
        ));
    }

    @GetMapping("/api/owner/rooms")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public ResponseEntity<Map<String, String>> ownerRooms() {
        return ResponseEntity.ok(Map.of(
                "message", "Room management – accessible by Owner and Admin",
                "access",  "ADMIN or OWNER"
        ));
    }

    @GetMapping("/api/owner/expenses")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public ResponseEntity<Map<String, String>> ownerExpenses() {
        return ResponseEntity.ok(Map.of(
                "message", "Expense reports – accessible by Owner and Admin",
                "access",  "ADMIN or OWNER"
        ));
    }

    // ---- TENANT zone ----
    @GetMapping("/api/tenant/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public ResponseEntity<Map<String, String>> tenantDashboard() {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to the Tenant Portal",
                "access",  "ADMIN, OWNER, or TENANT"
        ));
    }

    @GetMapping("/api/tenant/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public ResponseEntity<Map<String, String>> tenantPayments() {
        return ResponseEntity.ok(Map.of(
                "message", "Payment history – all roles can view",
                "access",  "ADMIN, OWNER, or TENANT"
        ));
    }

    @GetMapping("/api/tenant/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public ResponseEntity<Map<String, String>> tenantProfile() {
        return ResponseEntity.ok(Map.of(
                "message", "Tenant profile – all roles can view",
                "access",  "ADMIN, OWNER, or TENANT"
        ));
    }
}
