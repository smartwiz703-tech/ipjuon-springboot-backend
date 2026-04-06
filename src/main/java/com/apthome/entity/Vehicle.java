package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vehicle {
    private String id;
    private String residentId;
    private String licensePlate;
    private String model;
    private String qrStatus;       // NOT_ISSUED, VALID, EXPIRED
    private LocalDateTime qrExpiry;
    private String qrCode;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 조인 필드
    private String residentName;
    private String buildingCode;
    private String unitNumber;
}
