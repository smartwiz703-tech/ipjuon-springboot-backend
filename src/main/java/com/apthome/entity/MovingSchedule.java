package com.apthome.entity;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MovingSchedule {
    private String id;
    private String residentId;
    private String siteId;
    private String buildingCode;
    private String unitNumber;
    private String residentName;
    private String residentPhone;
    private LocalDate moveInDate;
    private String timeSlot;
    private String vehicleType;
    private String status;
    private String adminMemo;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
}
