package com.apthome.controller;

import com.apthome.entity.Defect;
import com.apthome.exception.CustomException;
import com.apthome.mapper.DefectHistoryMapper;
import com.apthome.mapper.DefectMapper;
import com.apthome.service.DefectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/defects")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER','CONTRACTOR','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminDefectController {

    private final DefectMapper defectMapper;
    private final DefectHistoryMapper historyMapper;
    private final DefectService defectService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getDefects(
            @RequestParam String siteId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(defectMapper.selectBySiteId(siteId, status, page * size, size)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDefect(@PathVariable String id) {
        Defect d = defectMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("하자 정보를 찾을 수 없습니다."));
        Map<String, Object> result = toMap(d);
        result.put("history", historyMapper.selectByDefectId(id).stream()
                .map(h -> Map.of("fromStatus", h.getFromStatus(), "toStatus", h.getToStatus(),
                        "comment", h.getComment() != null ? h.getComment() : "",
                        "createdAt", h.getCreatedAt()))
                .collect(Collectors.toList()));
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, String>> updateStatus(
            @PathVariable String id,
            @AuthenticationPrincipal String userId,
            @RequestBody Map<String, String> req) {
        defectService.updateStatus(id, req.get("status"), userId, req.get("comment"));
        return ResponseEntity.ok(Map.of("message", "상태가 변경되었습니다."));
    }

    private Map<String, Object> toMap(Defect d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", d.getId()); m.put("buildingCode", d.getBuildingCode());
        m.put("unitNumber", d.getUnitNumber()); m.put("category", d.getCategory());
        m.put("description", d.getDescription()); m.put("location", d.getLocation());
        m.put("isUrgent", d.isUrgent()); m.put("status", d.getStatus());
        m.put("assignedTo", d.getAssignedTo()); m.put("adminMemo", d.getAdminMemo());
        m.put("imageUrls", d.getImageUrls()); m.put("createdAt", d.getCreatedAt());
        return m;
    }
}
