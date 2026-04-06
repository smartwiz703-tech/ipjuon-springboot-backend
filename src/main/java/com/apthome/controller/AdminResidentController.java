package com.apthome.controller;

import com.apthome.entity.Resident;
import com.apthome.exception.CustomException;
import com.apthome.mapper.DefectMapper;
import com.apthome.mapper.PaymentMapper;
import com.apthome.mapper.ResidentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/residents")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminResidentController {

    private final ResidentMapper residentMapper;
    private final DefectMapper defectMapper;
    private final PaymentMapper paymentMapper;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getResidents(
            @RequestParam String siteId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(residentMapper.selectBySiteId(siteId, keyword, page * size, size)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getResident(@PathVariable String id) {
        Resident r = residentMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));
        Map<String, Object> result = toMap(r);
        result.put("defects", defectMapper.selectByResidentId(id).size());
        result.put("payments", paymentMapper.selectByResidentId(id).stream()
                .map(p -> Map.of("title", p.getTitle(), "status", p.getStatus(),
                        "totalAmount", p.getTotalAmount()))
                .collect(Collectors.toList()));
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Map<String, Object>> createResident(@RequestBody Map<String, Object> req) {
        Resident r = Resident.builder()
                .id(UUID.randomUUID().toString())
                .siteId((String) req.get("siteId"))
                .unitId((String) req.get("unitId"))
                .name((String) req.get("name"))
                .phone((String) req.get("phone"))
                .buildingCode((String) req.get("buildingCode"))
                .unitNumber((String) req.get("unitNumber"))
                .unitType((String) req.get("unitType"))
                .moveInDate(req.get("moveInDate") != null ? LocalDate.parse((String) req.get("moveInDate")) : null)
                .status("CONTRACTED")
                .notifyNotice(true)
                .notifyPayment(true)
                .notifyDefect(true)
                .build();
        residentMapper.insert(r);
        return ResponseEntity.ok(toMap(r));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Map<String, Object>> updateResident(
            @PathVariable String id, @RequestBody Map<String, Object> req) {
        Resident r = residentMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));
        if (req.containsKey("name"))       r.setName((String) req.get("name"));
        if (req.containsKey("phone"))      r.setPhone((String) req.get("phone"));
        if (req.containsKey("status"))     r.setStatus((String) req.get("status"));
        if (req.containsKey("moveInDate")) r.setMoveInDate(LocalDate.parse((String) req.get("moveInDate")));
        residentMapper.update(r);
        return ResponseEntity.ok(toMap(r));
    }

    private Map<String, Object> toMap(Resident r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId()); m.put("name", r.getName()); m.put("phone", r.getPhone());
        m.put("buildingCode", r.getBuildingCode()); m.put("unitNumber", r.getUnitNumber());
        m.put("unitType", r.getUnitType()); m.put("moveInDate", r.getMoveInDate());
        m.put("status", r.getStatus());
        return m;
    }
}
