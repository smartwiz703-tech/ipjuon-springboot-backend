package com.apthome.entity;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    private String id;
    private String residentId;
    private String title;
    private String type;
    private BigDecimal baseAmount;
    private BigDecimal extensionAmount;
    private BigDecimal optionAmount;
    private BigDecimal miscAmount;
    private Integer percentage;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private String confirmationNumber;
    private String status;
    private int sortOrder;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;

    public BigDecimal getTotalAmount() {
        BigDecimal total = BigDecimal.ZERO;
        if (baseAmount != null)      total = total.add(baseAmount);
        if (extensionAmount != null) total = total.add(extensionAmount);
        if (optionAmount != null)    total = total.add(optionAmount);
        if (miscAmount != null)      total = total.add(miscAmount);
        return total;
    }
}
