package com.apthome.controller;

import com.apthome.entity.Resident;
import com.apthome.exception.CustomException;
import com.apthome.mapper.ResidentMapper;
import com.apthome.mapper.UnitMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/permits")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminPermitController {

    private final ResidentMapper residentMapper;
    private final UnitMapper unitMapper;

    /** 입주증 발급 현황 목록 */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getPermits(
            @RequestParam String siteId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        List<Resident> residents = residentMapper.selectBySiteId(siteId, keyword, page * size, size);
        List<Map<String, Object>> result = residents.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("name", r.getName());
            m.put("phone", r.getPhone());
            m.put("buildingCode", r.getBuildingCode());
            m.put("unitNumber", r.getUnitNumber());
            m.put("permitApproved", r.isPermitApproved());
            m.put("qrIssued", r.isQrIssued());
            m.put("status", r.isPermitApproved() ? "발급완료" : "미발급");
            m.put("issuedAt", r.isPermitApproved() ? r.getUpdatedAt() : null);
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /** 입주증 발급 승인 */
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER')")
    public ResponseEntity<Map<String, Object>> approvePermit(@PathVariable String id) {
        Resident r = residentMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));
        r.setPermitApproved(true);
        r.setQrIssued(true);
        r.setUpdatedBy("SYSTEM");
        residentMapper.update(r);

        return ResponseEntity.ok(Map.of(
                "id", r.getId(),
                "name", r.getName(),
                "status", "발급완료",
                "issuedAt", LocalDateTime.now().toString()
        ));
    }

    /** 입주증 일괄 발급 승인 */
    @PostMapping("/approve-batch")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
    public ResponseEntity<Map<String, Object>> approveBatch(@RequestBody Map<String, Object> req) {
        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) req.get("ids");
        int count = 0;
        for (String id : ids) {
            residentMapper.selectById(id).ifPresent(r -> {
                r.setPermitApproved(true);
                r.setQrIssued(true);
                r.setUpdatedBy("SYSTEM");
                residentMapper.update(r);
            });
            count++;
        }
        return ResponseEntity.ok(Map.of("approvedCount", count));
    }
}
