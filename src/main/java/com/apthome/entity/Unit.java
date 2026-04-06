package com.apthome.entity;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Unit {
    private String id;
    private String siteId;
    private String buildingCode;
    private String unitNumber;
    private BigDecimal area;
    private String unitType;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    // 조인 컬럼
    private String residentName;
    private String residentPhone;
}
