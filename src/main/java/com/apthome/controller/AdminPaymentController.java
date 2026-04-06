package com.apthome.controller;

import com.apthome.entity.Payment;
import com.apthome.exception.CustomException;
import com.apthome.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/payments")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER','DEVELOPER')")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final PaymentMapper paymentMapper;

    @GetMapping("/resident/{residentId}")
    public ResponseEntity<List<Map<String, Object>>> getPaymentsByResident(@PathVariable String residentId) {
        return ResponseEntity.ok(paymentMapper.selectByResidentId(residentId)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createPayment(@RequestBody Map<String, Object> req) {
        Payment p = Payment.builder()
                .id(UUID.randomUUID().toString())
                .residentId((String) req.get("residentId"))
                .title((String) req.get("title"))
                .type((String) req.get("type"))
                .baseAmount(toBD(req.get("baseAmount")))
                .extensionAmount(toBD(req.get("extensionAmount")))
                .optionAmount(toBD(req.get("optionAmount")))
                .miscAmount(toBD(req.get("miscAmount")))
                .percentage(req.get("percentage") != null ? ((Number) req.get("percentage")).intValue() : null)
                .dueDate(req.get("dueDate") != null ? java.time.LocalDate.parse((String) req.get("dueDate")) : null)
                .status("PENDING")
                .sortOrder(req.get("sortOrder") != null ? ((Number) req.get("sortOrder")).intValue() : 0)
                .build();
        paymentMapper.insert(p);
        return ResponseEntity.ok(toMap(p));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<Map<String, String>> approvePayment(@PathVariable String id) {
        Payment p = paymentMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("납부 정보를 찾을 수 없습니다."));
        p.setStatus("PAID");
        paymentMapper.updatePaymentStatus(p);
        return ResponseEntity.ok(Map.of("message", "납부 승인 완료"));
    }

    private BigDecimal toBD(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return BigDecimal.valueOf(((Number) val).doubleValue());
        return new BigDecimal(val.toString());
    }

    private Map<String, Object> toMap(Payment p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId()); m.put("residentId", p.getResidentId());
        m.put("title", p.getTitle()); m.put("type", p.getType());
        m.put("totalAmount", p.getTotalAmount()); m.put("status", p.getStatus());
        m.put("dueDate", p.getDueDate()); m.put("paidDate", p.getPaidDate());
        m.put("confirmationNumber", p.getConfirmationNumber());
        return m;
    }
}
