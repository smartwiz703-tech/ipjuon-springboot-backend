package com.apthome.controller;

import com.apthome.entity.Vehicle;
import com.apthome.exception.CustomException;
import com.apthome.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/vehicles")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminVehicleController {

    private final VehicleMapper vehicleMapper;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getVehicles(
            @RequestParam String siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(
            vehicleMapper.selectBySiteId(siteId, page * size, size)
                .stream().map(this::toMap).collect(Collectors.toList())
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Map<String, Object>> createVehicle(@RequestBody Map<String, Object> req) {
        Vehicle v = Vehicle.builder()
                .id(UUID.randomUUID().toString())
                .residentId((String) req.get("residentId"))
                .licensePlate((String) req.get("licensePlate"))
                .model((String) req.getOrDefault("model", ""))
                .qrStatus("NOT_ISSUED")
                .createdBy("SYSTEM")
                .build();
        vehicleMapper.insert(v);
        return ResponseEntity.ok(toMap(v));
    }

    @PatchMapping("/{id}/qr")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER')")
    public ResponseEntity<Map<String, Object>> issueQr(@PathVariable String id) {
        Vehicle v = vehicleMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("차량 정보를 찾을 수 없습니다."));
        v.setQrStatus("VALID");
        v.setQrCode("QR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        v.setQrExpiry(LocalDateTime.now().plusYears(1));
        v.setUpdatedBy("SYSTEM");
        vehicleMapper.update(v);
        return ResponseEntity.ok(toMap(v));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Void> deleteVehicle(@PathVariable String id) {
        vehicleMapper.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toMap(Vehicle v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", v.getId());
        m.put("residentId", v.getResidentId());
        m.put("residentName", v.getResidentName());
        m.put("buildingCode", v.getBuildingCode());
        m.put("unitNumber", v.getUnitNumber());
        m.put("licensePlate", v.getLicensePlate());
        m.put("model", v.getModel());
        m.put("qrStatus", v.getQrStatus());
        m.put("qrCode", v.getQrCode());
        m.put("qrExpiry", v.getQrExpiry());
        m.put("createdAt", v.getCreatedAt());
        return m;
    }
}
