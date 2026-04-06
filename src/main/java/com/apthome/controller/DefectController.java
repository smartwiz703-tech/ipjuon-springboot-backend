package com.apthome.controller;

import com.apthome.entity.Defect;
import com.apthome.entity.DefectHistory;
import com.apthome.exception.CustomException;
import com.apthome.mapper.DefectHistoryMapper;
import com.apthome.mapper.DefectMapper;
import com.apthome.mapper.ResidentMapper;
import com.apthome.service.DefectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/defects")
@RequiredArgsConstructor
public class DefectController {

    private final DefectMapper defectMapper;
    private final DefectHistoryMapper historyMapper;
    private final ResidentMapper residentMapper;
    private final DefectService defectService;

    /** 내 하자 목록 */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getMyDefects(@AuthenticationPrincipal String residentId) {
        return ResponseEntity.ok(defectMapper.selectByResidentId(residentId)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    /** 하자 상세 */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDefect(
            @PathVariable String id,
            @AuthenticationPrincipal String residentId) {
        Defect defect = defectMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("하자 정보를 찾을 수 없습니다."));
        if (!defect.getResidentId().equals(residentId)) {
            throw CustomException.forbidden("접근 권한이 없습니다.");
        }
        Map<String, Object> result = toMap(defect);
        result.put("history", historyMapper.selectByDefectId(id).stream()
                .map(this::historyToMap).collect(Collectors.toList()));
        return ResponseEntity.ok(result);
    }

    /** 하자 접수 */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createDefect(
            @AuthenticationPrincipal String residentId,
            @RequestBody Map<String, Object> req) {

        var resident = residentMapper.selectById(residentId)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));

        Defect defect = Defect.builder()
                .id(UUID.randomUUID().toString())
                .siteId(resident.getSiteId())
                .residentId(residentId)
                .buildingCode(resident.getBuildingCode())
                .unitNumber(resident.getUnitNumber())
                .category((String) req.get("category"))
                .description((String) req.get("description"))
                .location((String) req.get("location"))
                .isUrgent(Boolean.TRUE.equals(req.get("isUrgent")))
                .imageUrls((String) req.get("imageUrls"))
                .status("SUBMITTED")
                .build();
        defectMapper.insert(defect);
        return ResponseEntity.ok(toMap(defect));
    }

    private Map<String, Object> toMap(Defect d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", d.getId()); m.put("category", d.getCategory());
        m.put("description", d.getDescription()); m.put("location", d.getLocation());
        m.put("isUrgent", d.isUrgent()); m.put("status", d.getStatus());
        m.put("imageUrls", d.getImageUrls()); m.put("adminMemo", d.getAdminMemo());
        m.put("createdAt", d.getCreatedAt()); m.put("resolvedAt", d.getResolvedAt());
        return m;
    }

    private Map<String, Object> historyToMap(DefectHistory h) {
        return Map.of("fromStatus", h.getFromStatus(), "toStatus", h.getToStatus(),
                "comment", h.getComment() != null ? h.getComment() : "",
                "createdAt", h.getCreatedAt());
    }
}
