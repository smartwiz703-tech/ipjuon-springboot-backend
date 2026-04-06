package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notice {
    private String id;
    private String siteId;
    private String authorId;
    private String title;
    private String content;
    private String type;
    private boolean isPinned;
    private boolean isPublished;
    private String imageUrl;
    private LocalDateTime publishedAt;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
