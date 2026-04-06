package com.apthome.controller;

import com.apthome.entity.Payment;
import com.apthome.exception.CustomException;
import com.apthome.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentMapper paymentMapper;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getMyPayments(@AuthenticationPrincipal String residentId) {
        return ResponseEntity.ok(paymentMapper.selectByResidentId(residentId)
                .stream().map(this::toMap).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPayment(
            @PathVariable String id,
            @AuthenticationPrincipal String residentId) {
        Payment p = paymentMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("납부 정보를 찾을 수 없습니다."));
        if (!p.getResidentId().equals(residentId)) {
            throw CustomException.forbidden("접근 권한이 없습니다.");
        }
        return ResponseEntity.ok(toMap(p));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<Map<String, String>> confirmPayment(
            @PathVariable String id,
            @AuthenticationPrincipal String residentId,
            @RequestBody Map<String, String> req) {
        Payment p = paymentMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("납부 정보를 찾을 수 없습니다."));
        if (!p.getResidentId().equals(residentId)) {
            throw CustomException.forbidden("접근 권한이 없습니다.");
        }
        p.setStatus("PENDING_CONFIRM");
        p.setPaidDate(LocalDate.now());
        p.setConfirmationNumber(req.get("confirmationNumber"));
        paymentMapper.updatePaymentStatus(p);
        return ResponseEntity.ok(Map.of("message", "납부 확인 요청이 접수되었습니다."));
    }

    private Map<String, Object> toMap(Payment p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId()); m.put("title", p.getTitle());
        m.put("type", p.getType()); m.put("totalAmount", p.getTotalAmount());
        m.put("baseAmount", p.getBaseAmount()); m.put("extensionAmount", p.getExtensionAmount());
        m.put("optionAmount", p.getOptionAmount()); m.put("miscAmount", p.getMiscAmount());
        m.put("percentage", p.getPercentage()); m.put("dueDate", p.getDueDate());
        m.put("paidDate", p.getPaidDate()); m.put("status", p.getStatus());
        m.put("sortOrder", p.getSortOrder());
        return m;
    }
}
