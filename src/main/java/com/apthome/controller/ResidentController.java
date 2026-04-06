package com.apthome.controller;

import com.apthome.entity.Resident;
import com.apthome.exception.CustomException;
import com.apthome.mapper.ResidentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/residents")
@RequiredArgsConstructor
public class ResidentController {

    private final ResidentMapper residentMapper;

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMyInfo(@AuthenticationPrincipal String residentId) {
        Resident r = residentMapper.selectById(residentId)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));

        return ResponseEntity.ok(Map.of(
                "id", r.getId(),
                "name", r.getName(),
                "phone", maskPhone(r.getPhone()),
                "dong", r.getBuildingCode(),
                "ho", r.getUnitNumber(),
                "unitType", r.getUnitType() != null ? r.getUnitType() : "",
                "notifyNotice", r.isNotifyNotice(),
                "notifyPayment", r.isNotifyPayment(),
                "notifyDefect", r.isNotifyDefect()
        ));
    }

    @PatchMapping("/me/notifications")
    public ResponseEntity<Map<String, String>> updateNotifications(
            @AuthenticationPrincipal String residentId,
            @RequestBody Map<String, Boolean> req) {
        Resident r = residentMapper.selectById(residentId)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));

        if (req.containsKey("notifyNotice"))  r.setNotifyNotice(req.get("notifyNotice"));
        if (req.containsKey("notifyPayment")) r.setNotifyPayment(req.get("notifyPayment"));
        if (req.containsKey("notifyDefect"))  r.setNotifyDefect(req.get("notifyDefect"));
        if (req.containsKey("notifyEvent"))   r.setNotifyEvent(req.get("notifyEvent"));
        if (req.containsKey("notifyMoveIn"))  r.setNotifyMoveIn(req.get("notifyMoveIn"));
        residentMapper.update(r);

        return ResponseEntity.ok(Map.of("message", "알림 설정이 변경되었습니다."));
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return phone;
        return phone.replaceAll("(\\d{3})(\\d{4})(\\d{4})", "$1-****-$3");
    }
}
