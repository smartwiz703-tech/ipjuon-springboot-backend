package com.apthome.controller;

import com.apthome.entity.AppUser;
import com.apthome.exception.CustomException;
import com.apthome.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AppUserMapper appUserMapper;
    private final PasswordEncoder passwordEncoder;

    /** 관리자 계정 목록 */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAccounts() {
        List<AppUser> users = appUserMapper.selectAll();
        return ResponseEntity.ok(users.stream().map(this::toMap).collect(Collectors.toList()));
    }

    /** 계정 상세 */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAccount(@PathVariable String id) {
        AppUser u = appUserMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("계정을 찾을 수 없습니다."));
        return ResponseEntity.ok(toMap(u));
    }

    /** 계정 생성 */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createAccount(@RequestBody Map<String, Object> req) {
        String email = (String) req.get("email");
        if (appUserMapper.selectByEmail(email).isPresent()) {
            throw CustomException.badRequest("이미 존재하는 이메일입니다.");
        }
        AppUser u = AppUser.builder()
                .id(UUID.randomUUID().toString())
                .email(email)
                .passwordHash(passwordEncoder.encode((String) req.get("password")))
                .name((String) req.get("name"))
                .phone((String) req.getOrDefault("phone", ""))
                .siteId((String) req.get("siteId"))
                .isActive(true)
                .createdBy("SYSTEM")
                .build();
        appUserMapper.insert(u);

        String role = (String) req.getOrDefault("role", "SITE_MANAGER");
        appUserMapper.insertRole(u.getId(), role, "SYSTEM");

        return ResponseEntity.ok(toMap(u));
    }

    /** 계정 활성/비활성 토글 */
    @PatchMapping("/{id}/active")
    public ResponseEntity<Map<String, Object>> toggleActive(
            @PathVariable String id, @RequestBody Map<String, Object> req) {
        boolean active = (Boolean) req.get("active");
        appUserMapper.updateActive(id, active, "SYSTEM");
        return ResponseEntity.ok(Map.of("id", id, "active", active));
    }

    /** 비밀번호 초기화 */
    @PatchMapping("/{id}/password")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @PathVariable String id, @RequestBody Map<String, Object> req) {
        AppUser u = appUserMapper.selectById(id)
                .orElseThrow(() -> CustomException.notFound("계정을 찾을 수 없습니다."));
        u.setPasswordHash(passwordEncoder.encode((String) req.get("password")));
        appUserMapper.updatePassword(id, u.getPasswordHash(), "SYSTEM");
        return ResponseEntity.ok(Map.of("id", id, "message", "비밀번호가 초기화되었습니다."));
    }

    private Map<String, Object> toMap(AppUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("email", u.getEmail());
        m.put("name", u.getName());
        m.put("phone", u.getPhone());
        m.put("siteId", u.getSiteId());
        m.put("active", u.isActive());
        m.put("roles", u.getRoles());
        m.put("createdAt", u.getCreatedAt());
        return m;
    }
}
