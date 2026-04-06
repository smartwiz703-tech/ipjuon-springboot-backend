package com.apthome.controller;

import com.apthome.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard(@RequestParam String siteId) {
        return ResponseEntity.ok(dashboardService.getDashboard(siteId));
    }
}
