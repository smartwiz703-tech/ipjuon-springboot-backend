package com.apthome.entity;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Inspection {
    private String id;
    private String residentId;
    private String siteId;
    private LocalDate scheduleDate;
    private String timeSlot;
    private String status;         // NOT_SCHEDULED, SCHEDULED, IN_PROGRESS, COMPLETED
    private LocalDateTime checkinTime;
    private String memo;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 조인 필드
    private String residentName;
    private String buildingCode;
    private String unitNumber;
    private String phone;
}
