package com.apthome.controller;

import com.apthome.entity.MovingSchedule;
import com.apthome.entity.Resident;
import com.apthome.exception.CustomException;
import com.apthome.mapper.MovingScheduleMapper;
import com.apthome.mapper.ResidentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/moving")
@RequiredArgsConstructor
public class MovingController {

    private final MovingScheduleMapper movingMapper;
    private final ResidentMapper residentMapper;

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMySchedule(@AuthenticationPrincipal String residentId) {
        return movingMapper.selectByResidentId(residentId)
                .map(this::toMap)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(Map.of()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createSchedule(
            @AuthenticationPrincipal String residentId,
            @RequestBody Map<String, Object> req) {

        Resident resident = residentMapper.selectById(residentId)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));

        if (movingMapper.selectByResidentId(residentId).isPresent()) {
            throw CustomException.conflict("이미 이사 예약이 존재합니다.");
        }

        MovingSchedule schedule = MovingSchedule.builder()
                .id(UUID.randomUUID().toString())
                .residentId(residentId)
                .siteId(resident.getSiteId())
                .buildingCode(resident.getBuildingCode())
                .unitNumber(resident.getUnitNumber())
                .residentName(resident.getName())
                .residentPhone(resident.getPhone())
                .moveInDate(LocalDate.parse((String) req.get("moveInDate")))
                .timeSlot((String) req.get("timeSlot"))
                .vehicleType((String) req.get("vehicleType"))
                .status("PENDING")
                .build();
        movingMapper.insert(schedule);
        return ResponseEntity.ok(toMap(schedule));
    }

    private Map<String, Object> toMap(MovingSchedule s) {
        return Map.of(
                "id", s.getId(),
                "moveInDate", s.getMoveInDate(),
                "timeSlot", s.getTimeSlot() != null ? s.getTimeSlot() : "",
                "vehicleType", s.getVehicleType() != null ? s.getVehicleType() : "",
                "status", s.getStatus(),
                "adminMemo", s.getAdminMemo() != null ? s.getAdminMemo() : ""
        );
    }
}
