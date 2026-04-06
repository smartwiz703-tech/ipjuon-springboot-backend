package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Defect {
    private String id;
    private String receiptNo;
    private String residentId;
    private String location;
    private String majorCategory;
    private String midCategory;
    private String minorCategory;
    private String guideItems;
    private int photoCount;
    private String photoData;
    private String photoPaths;
    private boolean urgent;
    private String status;
    private String assignedCompany;
    private LocalDateTime visitDate;
    private LocalDateTime completedAt;
    private String adminMemo;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
