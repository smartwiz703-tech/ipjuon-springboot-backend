package com.apthome.controller;

import com.apthome.service.QrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrController {

    private final QrService qrService;

    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> getMyQr(@AuthenticationPrincipal String residentId) {
        String qr = qrService.generateResidentQr(residentId);
        return ResponseEntity.ok(Map.of("qrCode", qr));
    }
}
