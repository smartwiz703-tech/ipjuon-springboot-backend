package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppUser {
    private String id;
    private String email;
    private String passwordHash;
    private String name;
    private String phone;
    private String siteId;
    private boolean isActive;
    private LocalDateTime lastLoginAt;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;

    // populated via JOIN (not stored in app_users table)
    private List<String> roles;
}
