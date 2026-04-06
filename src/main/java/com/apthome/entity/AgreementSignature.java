package com.apthome.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AgreementSignature {
    private String id;
    private String residentId;
    private String noticeId;
    private String signatureData;
    private boolean agreed;
    private String createdBy;
    private LocalDateTime signedAt;

    // 조인 필드
    private String residentName;
    private String buildingCode;
    private String unitNumber;
    private String noticeTitle;
}
