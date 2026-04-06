package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DefectHistory {
    private String id;
    private String defectId;
    private String status;
    private String description;
    private String changedBy;
    private String createdBy;
    private LocalDateTime changedAt;
}
