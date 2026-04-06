package com.apthome.entity;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Site {
    private String id;
    private String name;
    private String address;
    private Integer totalUnits;
    private Integer buildingCount;
    private LocalDate moveInStart;
    private LocalDate moveInEnd;
    private String status;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
