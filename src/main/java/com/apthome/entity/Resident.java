package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Resident {
    private String id;
    private String unitId;
    private String name;
    private String phone;
    private String carNumber;
    private boolean qrIssued;
    private boolean permitApproved;
    private String inspectionStatus;
    private boolean notifyNotice;
    private boolean notifyPayment;
    private boolean notifyDefect;
    private boolean notifyEvent;
    private boolean notifyMoveIn;
    private String siteId;
    private java.time.LocalDate moveInDate;
    private String status;
    private java.time.LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    // 조인 컬럼
    private String buildingCode;
    private String unitNumber;
    private String unitType;
}
