package com.apthome.controller;

import com.apthome.entity.Site;
import com.apthome.entity.Unit;
import com.apthome.exception.CustomException;
import com.apthome.mapper.SiteMapper;
import com.apthome.mapper.UnitMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER')")
@RequiredArgsConstructor
public class AdminSiteController {

    private final SiteMapper siteMapper;
    private final UnitMapper unitMapper;

    @GetMapping("/sites")
    public ResponseEntity<List<Map<String, Object>>> getSites() {
        return ResponseEntity.ok(siteMapper.selectAll().stream().map(this::siteToMap).collect(Collectors.toList()));
    }

    @PostMapping("/sites")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> createSite(@RequestBody Map<String, Object> req) {
        Site site = Site.builder()
                .id(UUID.randomUUID().toString())
                .name((String) req.get("name"))
                .address((String) req.get("address"))
                .totalUnits((Integer) req.get("totalUnits"))
                .buildingCount((Integer) req.get("buildingCount"))
                .moveInStart(req.get("moveInStart") != null ? LocalDate.parse((String) req.get("moveInStart")) : null)
                .moveInEnd(req.get("moveInEnd") != null ? LocalDate.parse((String) req.get("moveInEnd")) : null)
                .status("IN_PROGRESS")
                .build();
        siteMapper.insert(site);
        return ResponseEntity.ok(siteToMap(site));
    }

    @GetMapping("/sites/{id}")
    public ResponseEntity<Map<String, Object>> getSite(@PathVariable String id) {
        return ResponseEntity.ok(siteToMap(
                siteMapper.selectById(id).orElseThrow(() -> CustomException.notFound("현장을 찾을 수 없습니다."))));
    }

    @GetMapping("/units")
    public ResponseEntity<List<Map<String, Object>>> getUnits(
            @RequestParam String siteId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(unitMapper.selectBySiteId(siteId, keyword, page * size, size)
                .stream().map(this::unitToMap).collect(Collectors.toList()));
    }

    @PatchMapping("/units/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Map<String, String>> updateUnitStatus(
            @PathVariable String id, @RequestBody Map<String, String> req) {
        unitMapper.updateStatus(id, req.get("status"));
        return ResponseEntity.ok(Map.of("message", "상태가 변경되었습니다."));
    }

    private Map<String, Object> siteToMap(Site s) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", s.getId()); m.put("name", s.getName()); m.put("address", s.getAddress());
        m.put("totalUnits", s.getTotalUnits()); m.put("buildingCount", s.getBuildingCount());
        m.put("moveInStart", s.getMoveInStart()); m.put("moveInEnd", s.getMoveInEnd());
        m.put("status", s.getStatus());
        return m;
    }

    private Map<String, Object> unitToMap(Unit u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId()); m.put("buildingCode", u.getBuildingCode());
        m.put("unitNumber", u.getUnitNumber()); m.put("area", u.getArea());
        m.put("unitType", u.getUnitType()); m.put("status", u.getStatus());
        m.put("residentName", u.getResidentName()); m.put("residentPhone", u.getResidentPhone());
        return m;
    }
}
