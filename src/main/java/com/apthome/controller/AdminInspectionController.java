package com.apthome.controller;

import com.apthome.entity.Inspection;
import com.apthome.exception.CustomException;
import com.apthome.mapper.InspectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/inspections")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminInspectionController {

    private final InspectionMapper inspectionMapper;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getInspections(
            @RequestParam String siteId) {
        return ResponseEntity.ok(
            inspectionMapper.selectBySiteId(siteId)
                .stream().map(this::toMap).collect(Collectors.toList())
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER')")
    public ResponseEntity<Map<String, Object>> scheduleInspection(@RequestBody Map<String, Object> req) {
        Inspection ins = Inspection.builder()
                .id(UUID.randomUUID().toString())
                .residentId((String) req.get("residentId"))
                .siteId((String) req.get("siteId"))
                .scheduleDate(LocalDate.parse((String) req.get("scheduleDate")))
                .timeSlot((String) req.get("timeSlot"))
                .status("SCHEDULED")
                .createdBy("SYSTEM")
                .build();
        inspectionMapper.insertOrUpdate(ins);
        return ResponseEntity.ok(toMap(ins));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER')")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable String id, @RequestBody Map<String, Object> req) {
        Inspection ins = inspectionMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("사전점검 정보를 찾을 수 없습니다."));
        ins.setStatus((String) req.get("status"));
        if ("IN_PROGRESS".equals(req.get("status"))) {
            ins.setCheckinTime(LocalDateTime.now());
        }
        if (req.containsKey("memo")) ins.setMemo((String) req.get("memo"));
        ins.setUpdatedBy("SYSTEM");
        inspectionMapper.update(ins);
        return ResponseEntity.ok(toMap(ins));
    }

    private Map<String, Object> toMap(Inspection i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("residentId", i.getResidentId());
        m.put("residentName", i.getResidentName());
        m.put("buildingCode", i.getBuildingCode());
        m.put("unitNumber", i.getUnitNumber());
        m.put("phone", i.getPhone());
        m.put("scheduleDate", i.getScheduleDate());
        m.put("timeSlot", i.getTimeSlot());
        m.put("status", i.getStatus());
        m.put("checkinTime", i.getCheckinTime());
        m.put("memo", i.getMemo());
        return m;
    }
}
