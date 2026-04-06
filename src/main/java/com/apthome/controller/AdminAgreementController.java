package com.apthome.controller;

import com.apthome.entity.AgreementSignature;
import com.apthome.mapper.AgreementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/agreements")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminAgreementController {

    private final AgreementMapper agreementMapper;

    /** 동의서 서명 현황 목록 */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAgreements(
            @RequestParam String siteId) {
        List<AgreementSignature> list = agreementMapper.selectBySiteId(siteId);
        return ResponseEntity.ok(list.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /** 입주민별 동의서 현황 */
    @GetMapping("/resident/{residentId}")
    public ResponseEntity<List<Map<String, Object>>> getByResident(
            @PathVariable String residentId) {
        return ResponseEntity.ok(
            agreementMapper.selectByResidentId(residentId)
                .stream().map(this::toMap).collect(Collectors.toList())
        );
    }

    private Map<String, Object> toMap(AgreementSignature a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("residentId", a.getResidentId());
        m.put("residentName", a.getResidentName());
        m.put("buildingCode", a.getBuildingCode());
        m.put("unitNumber", a.getUnitNumber());
        m.put("noticeId", a.getNoticeId());
        m.put("noticeTitle", a.getNoticeTitle());
        m.put("agreed", a.isAgreed());
        m.put("signedAt", a.getSignedAt());
        return m;
    }
}
