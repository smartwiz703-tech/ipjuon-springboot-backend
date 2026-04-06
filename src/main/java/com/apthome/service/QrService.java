package com.apthome.service;

import com.apthome.entity.Resident;
import com.apthome.exception.CustomException;
import com.apthome.mapper.ResidentMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QrService {

    private final ResidentMapper residentMapper;

    public String generateResidentQr(String residentId) {
        Resident r = residentMapper.selectById(residentId)
                .orElseThrow(() -> CustomException.notFound("입주민 정보를 찾을 수 없습니다."));

        String content = String.format("입주ON|%s|%s동%s호|%d",
                r.getName(), r.getBuildingCode(), r.getUnitNumber(), System.currentTimeMillis());

        return toBase64Qr(content);
    }

    private String toBase64Qr(String content) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, 300, 300,
                    Map.of(EncodeHintType.MARGIN, 1));
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("QR 코드 생성 실패", e);
        }
    }
}
