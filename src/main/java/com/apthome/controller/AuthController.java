package com.apthome.controller;

import com.apthome.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 관리자 로그인 (이메일 + 비밀번호) */
    @PostMapping("/admin/login")
    public ResponseEntity<Map<String, String>> adminLogin(@RequestBody Map<String, String> req) {
        String token = authService.adminLogin(req.get("email"), req.get("password"));
        return ResponseEntity.ok(Map.of("token", token));
    }

    /** 입주민 OTP 발송 */
    @PostMapping("/otp/send")
    public ResponseEntity<Map<String, String>> sendOtp(@RequestBody Map<String, String> req) {
        authService.sendOtp(req.get("phone"));
        return ResponseEntity.ok(Map.of("message", "인증번호가 발송되었습니다."));
    }

    /** 입주민 OTP 검증 → JWT 발급 */
    @PostMapping("/otp/verify")
    public ResponseEntity<Map<String, String>> verifyOtp(@RequestBody Map<String, String> req) {
        String token = authService.verifyOtp(req.get("phone"), req.get("otp"));
        return ResponseEntity.ok(Map.of("token", token));
    }
}
