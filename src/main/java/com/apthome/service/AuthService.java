package com.apthome.service;

import com.apthome.entity.AppUser;
import com.apthome.entity.Resident;
import com.apthome.exception.CustomException;
import com.apthome.mapper.AppUserMapper;
import com.apthome.mapper.ResidentMapper;
import com.apthome.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserMapper appUserMapper;
    private final ResidentMapper residentMapper;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;
    private final SmsService smsService;

    private static final String OTP_PREFIX = "otp:";
    private static final int OTP_TTL_MINUTES = 5;

    // ── Admin login ──────────────────────────────────────────────────────────

    public String adminLogin(String email, String rawPassword) {
        AppUser user = appUserMapper.selectByEmail(email)
                .orElseThrow(() -> CustomException.unauthorized("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!user.isActive()) {
            throw CustomException.unauthorized("비활성화된 계정입니다.");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw CustomException.unauthorized("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        List<String> roles = appUserMapper.selectRolesByUserId(user.getId());
        appUserMapper.updateLastLogin(user.getId());
        return tokenProvider.createAdminToken(user.getId(), roles);
    }

    // ── Resident OTP ─────────────────────────────────────────────────────────

    public void sendOtp(String phone) {
        residentMapper.selectByPhone(phone)
                .orElseThrow(() -> CustomException.notFound("등록된 입주민 정보를 찾을 수 없습니다."));

        String otp = String.format("%06d", (int)(Math.random() * 1_000_000));
        redisTemplate.opsForValue().set(OTP_PREFIX + phone, otp, OTP_TTL_MINUTES, TimeUnit.MINUTES);
        smsService.sendOtp(phone, otp);
    }

    public String verifyOtp(String phone, String otp) {
        String stored = redisTemplate.opsForValue().get(OTP_PREFIX + phone);
        if (stored == null || !stored.equals(otp)) {
            throw CustomException.unauthorized("인증번호가 올바르지 않거나 만료되었습니다.");
        }
        redisTemplate.delete(OTP_PREFIX + phone);

        Resident resident = residentMapper.selectByPhone(phone)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));

        return tokenProvider.createResidentToken(resident.getId());
    }
}
