package com.apthome.controller;

import com.apthome.entity.*;
import com.apthome.mapper.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/admin/excel")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SITE_MANAGER')")
@RequiredArgsConstructor
public class ExcelController {

    private final ResidentMapper residentMapper;
    private final VehicleMapper vehicleMapper;
    private final UnitMapper unitMapper;
    private final SiteMapper siteMapper;

    /**
     * 입주민 일괄 등록 (Excel)
     * 컬럼: 동, 호수, 이름, 연락처
     */
    @PostMapping("/residents")
    public ResponseEntity<Map<String, Object>> uploadResidents(
            @RequestParam("file") MultipartFile file,
            @RequestParam String siteId) throws IOException {

        int success = 0, fail = 0;
        List<String> errors = new ArrayList<>();

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String buildingCode = getCellString(row, 0);
                    String unitNumber   = getCellString(row, 1);
                    String name         = getCellString(row, 2);
                    String phone        = getCellString(row, 3);

                    if (buildingCode.isBlank() || unitNumber.isBlank() || name.isBlank()) {
                        errors.add("Row " + (i+1) + ": 필수값 누락");
                        fail++; continue;
                    }

                    // unit 조회
                    String unitId = unitMapper.selectByBuildingAndNumber(siteId, buildingCode, unitNumber)
                            .map(Unit::getId)
                            .orElse(null);

                    Resident r = Resident.builder()
                            .id(UUID.randomUUID().toString())
                            .unitId(unitId)
                            .name(name)
                            .phone(phone)
                            .buildingCode(buildingCode)
                            .unitNumber(unitNumber)
                            .notifyNotice(true).notifyPayment(true)
                            .notifyDefect(true).notifyMoveIn(true)
                            .createdBy("EXCEL_UPLOAD")
                            .build();
                    residentMapper.insert(r);
                    success++;
                } catch (Exception e) {
                    errors.add("Row " + (i+1) + ": " + e.getMessage());
                    fail++;
                }
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", success, "fail", fail, "errors", errors
        ));
    }

    /**
     * 세대 일괄 등록 (Excel)
     * 컬럼: 동, 호수, 전용면적, 세대유형
     */
    @PostMapping("/units")
    public ResponseEntity<Map<String, Object>> uploadUnits(
            @RequestParam("file") MultipartFile file,
            @RequestParam String siteId) throws IOException {

        int success = 0, fail = 0;
        List<String> errors = new ArrayList<>();

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String buildingCode = getCellString(row, 0);
                    String unitNumber   = getCellString(row, 1);
                    String area         = getCellString(row, 2);
                    String unitType     = getCellString(row, 3);

                    if (buildingCode.isBlank() || unitNumber.isBlank()) {
                        errors.add("Row " + (i+1) + ": 동/호수 누락");
                        fail++; continue;
                    }

                    Unit u = Unit.builder()
                            .id(UUID.randomUUID().toString())
                            .siteId(siteId)
                            .buildingCode(buildingCode)
                            .unitNumber(unitNumber)
                            .area(area.isBlank() ? null : new java.math.BigDecimal(area))
                            .unitType(unitType.isBlank() ? null : unitType)
                            .status("VACANT")
                            .createdBy("EXCEL_UPLOAD")
                            .build();
                    unitMapper.insert(u);
                    success++;
                } catch (Exception e) {
                    errors.add("Row " + (i+1) + ": " + e.getMessage());
                    fail++;
                }
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", success, "fail", fail, "errors", errors
        ));
    }

    /**
     * 차량 일괄 등록 (Excel)
     * 컬럼: 동, 호수, 차량번호, 차종
     */
    @PostMapping("/vehicles")
    public ResponseEntity<Map<String, Object>> uploadVehicles(
            @RequestParam("file") MultipartFile file,
            @RequestParam String siteId) throws IOException {

        int success = 0, fail = 0;
        List<String> errors = new ArrayList<>();

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String buildingCode  = getCellString(row, 0);
                    String unitNumber    = getCellString(row, 1);
                    String licensePlate  = getCellString(row, 2);
                    String model         = getCellString(row, 3);

                    if (licensePlate.isBlank()) {
                        errors.add("Row " + (i+1) + ": 차량번호 누락");
                        fail++; continue;
                    }

                    // resident 조회
                    Optional<String> residentId = unitMapper
                            .selectByBuildingAndNumber(siteId, buildingCode, unitNumber)
                            .map(u -> residentMapper.selectByUnitId(u.getId()).map(Resident::getId).orElse(null));

                    Vehicle v = Vehicle.builder()
                            .id(UUID.randomUUID().toString())
                            .residentId(residentId.orElse(null))
                            .licensePlate(licensePlate)
                            .model(model)
                            .qrStatus("NOT_ISSUED")
                            .createdBy("EXCEL_UPLOAD")
                            .build();
                    vehicleMapper.insert(v);
                    success++;
                } catch (Exception e) {
                    errors.add("Row " + (i+1) + ": " + e.getMessage());
                    fail++;
                }
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", success, "fail", fail, "errors", errors
        ));
    }

    /**
     * 엑셀 템플릿 다운로드용 헤더 정보 반환
     */
    @GetMapping("/template/{type}")
    public ResponseEntity<Map<String, Object>> getTemplate(@PathVariable String type) {
        Map<String, List<String>> templates = Map.of(
                "residents", List.of("동", "호수", "이름", "연락처"),
                "units",     List.of("동", "호수", "전용면적(㎡)", "세대유형"),
                "vehicles",  List.of("동", "호수", "차량번호", "차종")
        );
        List<String> headers = templates.getOrDefault(type, List.of());
        return ResponseEntity.ok(Map.of("type", type, "headers", headers));
    }

    /** 셀 값을 String으로 추출 */
    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) yield cell.getLocalDateTimeCellValue().toString();
                double val = cell.getNumericCellValue();
                yield val == Math.floor(val) ? String.valueOf((long) val) : String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
