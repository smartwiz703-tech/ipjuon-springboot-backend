package com.apthome.service;

import com.apthome.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UnitMapper unitMapper;
    private final DefectMapper defectMapper;
    private final PaymentMapper paymentMapper;
    private final MovingScheduleMapper movingMapper;

    public Map<String, Object> getDashboard(String siteId) {
        Map<String, Object> kpi = new HashMap<>();

        long vacant      = unitMapper.selectCountBySiteIdAndStatus(siteId, "VACANT");
        long contracted  = unitMapper.selectCountBySiteIdAndStatus(siteId, "CONTRACTED");
        long inspected   = unitMapper.selectCountBySiteIdAndStatus(siteId, "INSPECTION_DONE");
        long movedIn     = unitMapper.selectCountBySiteIdAndStatus(siteId, "MOVED_IN");
        long total       = vacant + contracted + inspected + movedIn;

        kpi.put("totalUnits", total);
        kpi.put("movedInUnits", movedIn);
        kpi.put("moveInRate", total > 0 ? Math.round(movedIn * 100.0 / total) : 0);

        Map<String, Long> defectCounts = new HashMap<>();
        defectCounts.put("SUBMITTED", 0L); defectCounts.put("ASSIGNED", 0L);
        defectCounts.put("IN_PROGRESS", 0L); defectCounts.put("COMPLETED", 0L);
        defectMapper.selectCountByStatusForSite(siteId)
                .forEach(row -> defectCounts.put(row.get("status").toString(), ((Number) row.get("cnt")).longValue()));

        kpi.put("defects", defectCounts);
        kpi.put("urgentDefects", defectMapper.selectUrgentBySiteId(siteId).size());
        kpi.put("pendingPayments", paymentMapper.selectCountPendingBySiteId(siteId));
        kpi.put("todayMovings", movingMapper.selectBySiteIdAndDate(siteId, LocalDate.now()).size());

        return kpi;
    }
}
