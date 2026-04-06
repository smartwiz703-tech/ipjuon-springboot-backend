package com.apthome.service;

import com.apthome.entity.Defect;
import com.apthome.entity.DefectHistory;
import com.apthome.exception.CustomException;
import com.apthome.mapper.DefectHistoryMapper;
import com.apthome.mapper.DefectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefectService {

    private final DefectMapper defectMapper;
    private final DefectHistoryMapper historyMapper;

    @Transactional
    public void updateStatus(String defectId, String newStatus, String changedBy, String comment) {
        Defect defect = defectMapper.selectById(defectId)
                .orElseThrow(() -> CustomException.notFound("하자 정보를 찾을 수 없습니다."));

        String oldStatus = defect.getStatus();
        defect.setStatus(newStatus);
        defectMapper.update(defect);

        DefectHistory history = DefectHistory.builder()
                .id(UUID.randomUUID().toString())
                .defectId(defectId)
                .changedBy(changedBy)
                .fromStatus(oldStatus)
                .toStatus(newStatus)
                .comment(comment)
                .build();
        historyMapper.insert(history);
    }
}
