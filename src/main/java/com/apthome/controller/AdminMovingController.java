package com.apthome.controller;

import com.apthome.entity.MovingSchedule;
import com.apthome.exception.CustomException;
import com.apthome.mapper.MovingScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/moving")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER','CS_CENTER','CS_AGENT')")
@RequiredArgsConstructor
public class AdminMovingController {

    private final MovingScheduleMapper movingMapper;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getSchedules(
            @RequestParam String siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(movingMapper.selectBySiteId(siteId, page * size, size)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @GetMapping("/date")
    public ResponseEntity<List<Map<String, Object>>> getSchedulesByDate(
            @RequestParam String siteId,
            @RequestParam String date) {
        return ResponseEntity.ok(movingMapper.selectBySiteIdAndDate(siteId, LocalDate.parse(date))
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateSchedule(
            @PathVariable String id, @RequestBody Map<String, Object> req) {
        MovingSchedule s = movingMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("이사 예약을 찾을 수 없습니다."));
        if (req.containsKey("status"))    s.setStatus((String) req.get("status"));
        if (req.containsKey("adminMemo")) s.setAdminMemo((String) req.get("adminMemo"));
        movingMapper.update(s);
        return ResponseEntity.ok(toMap(s));
    }

    private Map<String, Object> toMap(MovingSchedule s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId()); m.put("residentName", s.getResidentName());
        m.put("residentPhone", s.getResidentPhone());
        m.put("buildingCode", s.getBuildingCode()); m.put("unitNumber", s.getUnitNumber());
        m.put("moveInDate", s.getMoveInDate()); m.put("timeSlot", s.getTimeSlot());
        m.put("vehicleType", s.getVehicleType()); m.put("status", s.getStatus());
        m.put("adminMemo", s.getAdminMemo());
        return m;
    }
}
