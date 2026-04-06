package com.apthome.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * SMS 발송 서비스.
 * 실제 서비스에서는 coolsms, NHN Cloud 등의 SDK로 교체하세요.
 */
@Service
@Slf4j
public class SmsService {

    @Value("${sms.api-key:}")
    private String apiKey;

    @Value("${sms.sender:}")
    private String sender;

    public void sendOtp(String phone, String otp) {
        // TODO: 실제 SMS 발송 SDK 연동
        // 예: CoolSMS, NHN Cloud SMS, Naver SENS 등
        log.info("[SMS] To: {} | OTP: {}", phone, otp);
        // 개발 환경에서는 로그로만 출력
    }

    public void send(String phone, String message) {
        log.info("[SMS] To: {} | Message: {}", phone, message);
        // TODO: SDK 연동
    }
}
