package com.innopam.kcd.cdi.service;

import java.io.ByteArrayOutputStream;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.innopam.kcd.cdi.config.CdiApiCode;
import com.innopam.kcd.cdi.exception.CdiException;
import com.innopam.kcd.cdi.entity.EntityAdmPnuDetectMast;
import com.innopam.kcd.cdi.entity.EntityAdmUpld;
import com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.mapper.postgres.AdmMapper;
import com.innopam.kcd.cdi.mapper.postgres.ChnMapper;
import com.innopam.kcd.cdi.mapper.oracle.NgnpMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class AdmServiceImpl implements AdmService {

    private final AdmMapper admMapper;
    private final ChnMapper chnMapper;
    private final NgnpMapper ngnpMapper;


    @Override
    @Transactional
    public String registPnuFromOracle(EntityAdmPnuDetectMast mastParam) throws Exception {
        log.info("Registering PNU from Oracle: {}", mastParam);

        // 1. Audit fields
        if (mastParam.getCrtEpno() == null) mastParam.setCrtEpno("123456");
        if (mastParam.getCrtIp() == null)   mastParam.setCrtIp("127.0.0.1");
        if (mastParam.getChgEpno() == null) mastParam.setChgEpno("123456");
        if (mastParam.getChgIp() == null)   mastParam.setChgIp("127.0.0.1");

        // 2. Insert Master
        admMapper.insertAdmPnuDetectMast(mastParam);
        String admDtctMstId = mastParam.getAdmDtctMstId();
        if (admDtctMstId == null) {
            throw new CdiException(CdiApiCode.ERR_INTERNAL_LOGIC, "Failed to generate master ID");
        }

        // 3. Execution Status: READY
        admDetectMastExcnInsert(admDtctMstId, com.innopam.kcd.cdi.config.ChnDetectExcnStep.READY);

        // 4. Start Async Processing
        new Thread(() -> {
            processOracleAsync(admDtctMstId, mastParam);
        }).start();

        return admDtctMstId;
    }

    private void processOracleAsync(String admDtctMstId, EntityAdmPnuDetectMast mastParam) {
        log.info("[{}] Async Oracle upload started", admDtctMstId);
        try {
            // 4. Get PNUs from Oracle
            admDetectMastExcnInsert(admDtctMstId, com.innopam.kcd.cdi.config.ChnDetectExcnStep.LOAD, 0);
            List<String> pnus = ngnpMapper.rlaTtlExmnTrgtMstPnuSelect();

            // 5. Batch Insert to PostgreSQL
            List<EntityAdmUpld> upldList = new ArrayList<>();
            java.util.HashSet<String> seenPnus = new java.util.HashSet<>();
            int batchSize = 2000;
            int totalRows = pnus.size();
            int processed = 0;

            for (String pnu : pnus) {
                if (isBlank(pnu) || !seenPnus.add(pnu)) {
                    continue;
                }

                upldList.add(EntityAdmUpld.builder()
                        .admDtctMstId(admDtctMstId)
                        .pnu(pnu)
                        .addr("") // Address not available in target source
                        .build());
                processed++;

                if (upldList.size() >= batchSize) {
                    admMapper.insertAdmUpldList(upldList);
                    upldList.clear();

                    int progress = Math.min(70, (int) Math.round(processed * 70.0 / totalRows));
                    admDetectMastExcnInsert(admDtctMstId, com.innopam.kcd.cdi.config.ChnDetectExcnStep.LOAD, progress);
                }
            }

            if (!upldList.isEmpty()) {
                admMapper.insertAdmUpldList(upldList);
            }

            admDetectMastExcnInsert(admDtctMstId, com.innopam.kcd.cdi.config.ChnDetectExcnStep.UPLOAD_DONE, 70);
            log.info("[{}] Oracle PNU load completed. Total: {}", admDtctMstId, totalRows);

            // 6. Run Mapping
            runDetection(mastParam);
        } catch (Exception e) {
            log.error("[{}] Async Oracle upload failed", admDtctMstId, e);
            admDetectMastExcnInsertError(admDtctMstId, e.getMessage());
        }
    }

    private void admDetectMastExcnInsert(String admDtctMstId, com.innopam.kcd.cdi.config.ChnDetectExcnStep step) {
        admDetectMastExcnInsert(admDtctMstId, step, null);
    }

    private void admDetectMastExcnInsert(String admDtctMstId, com.innopam.kcd.cdi.config.ChnDetectExcnStep step,
            Integer excnPgrt) {
        com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn entity = new com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn();
        entity.setAdmDtctMstId(admDtctMstId);
        entity.setStep(step);
        if (excnPgrt != null) {
            entity.setExcnPgrt(Integer.toString(excnPgrt));
        }
        admMapper.deleteAdmDetectMastExcn(entity);
        admMapper.insertAdmDetectMastExcn(entity);
    }

    private void admDetectMastExcnInsertError(String admDtctMstId, String errMsg) {
        com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn entity = new com.innopam.kcd.cdi.entity.EntityAdmDetectMastExcn();
        entity.setAdmDtctMstId(admDtctMstId);
        entity.setErrMsg(errMsg);
        entity.setErrCd("-1");

        // Set Error Step info
        // Since there is no ERROR step in enum, we use NONE or a dummy value.
        // However, excn_step_cd is NOT NULL VARCHAR(2). NONE is 0.
        // Let's use 99 for Error if applicable, or just reuse NONE(0) with error
        // message?
        // But NONE might be misleading.
        // Let's try to set it to '99' manually if possible, but the entity uses
        // setStep(Enum).
        // If I use setStep(NONE), code is "0", step is "none".
        // Let's us NONE for now as it is safest without modifying Enum,
        // OR better: use the last known step? But we don't know it here easily without
        // passing it.
        // Let's use NONE(0).
        entity.setStep(com.innopam.kcd.cdi.config.ChnDetectExcnStep.NONE);

        admMapper.insertAdmDetectMastExcn(entity);
    }

    @Override
    public List<EntityAdmUpld> getUploadList(String admDtctMstId) {
        java.util.HashMap<String, Object> params = new java.util.HashMap<>();
        params.put("admDtctMstId", admDtctMstId);
        return admMapper.selectAdmUpldList(params);
    }

    @Override
    @Transactional
    public void runDetection(EntityAdmPnuDetectMast param) {
        log.info("Running detection request: admDtctMstId={}, cprsYr={}, crtrYr={}",
                param.getAdmDtctMstId(), param.getCprsYr(), param.getCrtrYr());

        // 1. Ensure cprsYr and crtrYr are available (fetch from DB if missing in param)
        if (isBlank(param.getCprsYr()) || isBlank(param.getCrtrYr())) {
            EntityAdmPnuDetectMast stored = admMapper.selectAdmPnuDetectMast(param.getAdmDtctMstId());
            if (stored != null) {
                if (isBlank(param.getCprsYr()))
                    param.setCprsYr(stored.getCprsYr());
                if (isBlank(param.getCrtrYr()))
                    param.setCrtrYr(stored.getCrtrYr());
            }
        }

        // 2. Validate Years
        if (isBlank(param.getCprsYr()) || isBlank(param.getCrtrYr())) {
            throw new CdiException(CdiApiCode.ERR_BAD_REQUEST, "Comparison Year (cprsYr) and Criteria Year (crtrYr) are required for detection.");
        }

        // 3. Resolve chnDtctMstId using Years
        EntityChnDetectMast latest = findLatestChnDetectMast(param.getCprsYr(), param.getCrtrYr());
        if (latest == null || isBlank(latest.getChnDtctMstId())) {
            throw new CdiException(CdiApiCode.ERR_DATA_NOT_FOUND, String.format(
                    "No matching Change Detection Master found for cprsYr=%s, crtrYr=%s",
                    param.getCprsYr(), param.getCrtrYr()));
        }

        // Always override/set the chnDtctMstId derived from years
        param.setChnDtctMstId(latest.getChnDtctMstId());
        log.info("Resolved chnDtctMstId={} for years {}/{}", param.getChnDtctMstId(), param.getCprsYr(),
                param.getCrtrYr());

        // 4. Update Status and Execute Mapping
        admDetectMastExcnInsert(param.getAdmDtctMstId(), com.innopam.kcd.cdi.config.ChnDetectExcnStep.MPNG, 70);

        // Delete existing mapping
        admMapper.deleteAdmDetectMapping(param);

        // Insert new mapping
        admMapper.insertAdmDetectMapping(param);

        admDetectMastExcnInsert(param.getAdmDtctMstId(), com.innopam.kcd.cdi.config.ChnDetectExcnStep.DONE, 100);
    }

    private EntityChnDetectMast findLatestChnDetectMast(String cprsYr, String crtrYr) {
        List<EntityChnDetectMast> latestList = chnMapper.chnDetectMastSelectLatest();
        for (EntityChnDetectMast mast : latestList) {
            if (cprsYr.equals(mast.getCprsYr()) && crtrYr.equals(mast.getCrtrYr())) {
                return mast;
            }
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String readPnu(Row row, int pnuIndex) {
        if (row == null || row.getCell(pnuIndex) == null) {
            return "";
        }
        try {
            return row.getCell(pnuIndex).getStringCellValue();
        } catch (Exception e) {
            try {
                return String.valueOf((long) row.getCell(pnuIndex).getNumericCellValue());
            } catch (Exception e2) {
                log.warn("Failed to parse PNU at row " + (row.getRowNum() + 1), e2);
                return "";
            }
        }
    }

    private int countValidRows(Sheet sheet, int startRow, int pnuIndex) {
        if (sheet == null) {
            return 0;
        }
        int total = 0;
        for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null)
                continue;
            String pnu = readPnu(row, pnuIndex);
            if (!isBlank(pnu)) {
                total++;
            }
        }
        return total;
    }

    @Override
    public List<Map<String, Object>> getDetectionResult(EntityAdmPnuDetectMast param) {
        List<Map<String, Object>> resultList = admMapper.selectAdmDetectMappingList(param);

        // Convert codes to names
        Map<String, String> codeMap = getCodeNameMap();
        for (Map<String, Object> map : resultList) {
            String chnCd = (String) map.get("chnCd");
            if (chnCd != null) map.put("chnCd", codeMap.getOrDefault(chnCd, chnCd));

            String bfClsCd = (String) map.get("bfClsCd");
            if (bfClsCd != null) map.put("bfClsCd", codeMap.getOrDefault(bfClsCd, bfClsCd));

            String afClsCd = (String) map.get("afClsCd");
            if (afClsCd != null) map.put("afClsCd", codeMap.getOrDefault(afClsCd, afClsCd));
        }

        return resultList;
    }

    @Override
    public Map<String, Object> getDetectionResult(EntityAdmPnuDetectMast param, int page, int size) {
        param.setLimit(size);
        param.setOffset((page - 1) * size);

        List<Map<String, Object>> list = admMapper.selectAdmDetectMappingList(param);
        int count = admMapper.selectAdmDetectMappingListCount(param);

        // Convert codes to names
        Map<String, String> codeMap = getCodeNameMap();
        for (Map<String, Object> map : list) {
            String chnCd = (String) map.get("chnCd");
            if (chnCd != null) map.put("chnCd", codeMap.getOrDefault(chnCd, chnCd));

            String bfClsCd = (String) map.get("bfClsCd");
            if (bfClsCd != null) map.put("bfClsCd", codeMap.getOrDefault(bfClsCd, bfClsCd));

            String afClsCd = (String) map.get("afClsCd");
            if (afClsCd != null) map.put("afClsCd", codeMap.getOrDefault(afClsCd, afClsCd));
        }

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", list);
        result.put("count", count);
        return result;
    }

    private Map<String, String> getCodeNameMap() {
        List<com.innopam.kcd.cdi.entity.EntityChnDetectCode> codes = chnMapper.chnDetectCodeSelect(new java.util.HashMap<>());
        Map<String, String> map = new java.util.HashMap<>();
        for (com.innopam.kcd.cdi.entity.EntityChnDetectCode code : codes) {
            map.put(code.getCode(), code.getCodeNm());
        }
        return map;
    }

    @Override
    public byte[] downloadResultExcel(String admDtctMstId) throws Exception {
        // 1. Get Detection Results
        List<Map<String, Object>> resultList = admMapper.selectAdmDetectMappingList(
                EntityAdmPnuDetectMast.builder().admDtctMstId(admDtctMstId).build());

        // Get Code Map
        Map<String, String> codeMap = getCodeNameMap();

        // 2. Load Template
        ClassPathResource resource = new ClassPathResource("static/upload_template.xlsx");
        if (!resource.exists()) {
            throw new CdiException(CdiApiCode.ERR_FILE_NOT_FOUND, "Template file not found: static/upload_template.xlsx");
        }

        try (java.io.InputStream is = resource.getInputStream();
                XSSFWorkbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            String[] newHeaders = {
                    "주소", "이전년도(비교년도)",
                    "이후년도(기준년도)", "차수", "변화여부",
                    "변화정확도", "변화코드", "이전탐지클래스",
                    "이전탐지 정확도", "이후탐지 클래스", "이후탐지 정확도",
                    "pnu면적", "탐지면적", "pnu n 탐지면적"
            };

            // Setup Custom RGB Colors
            // Lighter gray for Data Columns 0, 1 (RGB 240, 240, 240)
            org.apache.poi.xssf.usermodel.XSSFColor dataGray = new org.apache.poi.xssf.usermodel.XSSFColor(
                    new byte[] { (byte) 219, (byte) 219, (byte) 219 }, null);

            // Create Bold Style
            org.apache.poi.xssf.usermodel.XSSFCellStyle boldStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            boldStyle.setFont(boldFont);
            boldStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            boldStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
            boldStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            boldStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            boldStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            boldStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            // Create Normal Centered Style
            org.apache.poi.xssf.usermodel.XSSFCellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            centerStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
            centerStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            centerStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            centerStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            centerStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            // 1. Title Row (Merged Rows 0 & 1)
            Row titleRow = sheet.getRow(0);
            if (titleRow == null)
                titleRow = sheet.createRow(0);
            if (sheet.getRow(1) == null)
                sheet.createRow(1);

            // Create Title Style (Centered, Large Font)
            org.apache.poi.xssf.usermodel.XSSFCellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 24);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
            titleStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            titleStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            titleStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            titleStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("행정 자산 데이터");
            titleCell.setCellStyle(titleStyle);

            // Remove existing merged regions to prevent overlap error
            for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
                sheet.removeMergedRegion(i);
            }

            // Span across PNU + newHeaders (total 15 columns: 0 to 14)
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 1, 0, newHeaders.length));

            // 2. Header Row (Row Index 2)
            Row headerRow = sheet.getRow(2);
            if (headerRow == null)
                headerRow = sheet.createRow(2);

            // Column 0: PNU
            org.apache.poi.ss.usermodel.Cell pnuHeaderCell = headerRow.createCell(0);
            pnuHeaderCell.setCellValue("pnu");
            pnuHeaderCell.setCellStyle(boldStyle);

            // Column 1 and onwards: newHeaders
            int resultStartCol = 1;
            for (int i = 0; i < newHeaders.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(resultStartCol + i);
                cell.setCellValue(newHeaders[i]);
                // Center all headers, Bold specific ones
                if (i != 0 && i != 5 && i != 8) {
                    cell.setCellStyle(boldStyle);
                } else {
                    cell.setCellStyle(centerStyle);
                }
            }

            // Create Data Style (Thin Borders)
            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.HAIR);
            dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.HAIR);
            dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.HAIR);
            dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.HAIR);

            // Create Gray Data Style
            org.apache.poi.xssf.usermodel.XSSFCellStyle grayDataStyle = (org.apache.poi.xssf.usermodel.XSSFCellStyle) workbook
                    .createCellStyle();
            grayDataStyle.cloneStyleFrom(dataStyle);
            grayDataStyle.setFillForegroundColor(dataGray);
            grayDataStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

            // Data Rows (Start from Row 4 / Index 3)
            int rowIdx = 3;
            for (Map<String, Object> map : resultList) {
                Row row = sheet.getRow(rowIdx);
                if (row == null)
                    row = sheet.createRow(rowIdx);
                rowIdx++;

                // Helper to create styled cell (Fix effectively final error)
                final Row currentRow = row;
                java.util.function.BiConsumer<Integer, String> createCell = (c, val) -> {
                    org.apache.poi.ss.usermodel.Cell cell = currentRow.createCell(c);
                    cell.setCellValue(val != null ? val : "");
                    // Apply gray background for colIdx 0 or 1
                    if (c == 0 || c == 1) {
                        cell.setCellStyle(grayDataStyle);
                    } else {
                        cell.setCellStyle(dataStyle);
                    }
                };

                // PNU (A)
                createCell.accept(0, (String) map.get("pnu"));
                // Addr (B)
                createCell.accept(1, (String) map.get("addr"));

                int col = resultStartCol + 1; // Starting from index 2 if resultStartCol is 1

                createCell.accept(col++, (String) map.get("cprsYr"));
                createCell.accept(col++, (String) map.get("crtrYr"));
                createCell.accept(col++, (String) map.get("chnDtctSno"));

                // chg_yn
                createCell.accept(col++, "Y");

                Object prob = map.get("chnDtctProb");
                createCell.accept(col++, prob != null ? prob.toString() : "");

                String chnCd = (String) map.get("chnCd");
                createCell.accept(col++, codeMap.getOrDefault(chnCd, chnCd));

                String bfClsCd = (String) map.get("bfClsCd");
                createCell.accept(col++, codeMap.getOrDefault(bfClsCd, bfClsCd));

                Object bfProb = map.get("bfClsProb");
                createCell.accept(col++, bfProb != null ? bfProb.toString() : "");

                String afClsCd = (String) map.get("afClsCd");
                createCell.accept(col++, codeMap.getOrDefault(afClsCd, afClsCd));

                Object afProb = map.get("afClsProb");
                createCell.accept(col++, afProb != null ? afProb.toString() : "");

                Object pnuSqms = map.get("pnuSqms");
                createCell.accept(col++, pnuSqms != null ? pnuSqms.toString() : "");

                Object chnDtctSqms = map.get("chnDtctSqms");
                createCell.accept(col++, chnDtctSqms != null ? chnDtctSqms.toString() : "");

                Object pnuDtctSqms = map.get("pnuDtctSqms");
                createCell.accept(col++, pnuDtctSqms != null ? pnuDtctSqms.toString() : "");
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        }
    }

    @Override
    @Transactional
    public List<EntityAdmPnuDetectMast> getAdmDetectMastList(String reqEpno) {
        // 1. Delete old data (older than 1 week)
        List<String> oldIds = admMapper.selectOldAdmDtctMstIds(reqEpno);
        if (oldIds != null) {
            for (String id : oldIds) {
                try {
                    // Call delete method directly (self-invocation requires care with @Transactional proxy,
                    // but since this method is also @Transactional, it's fine or we call mapper directly.
                    // Calling deleteAdmDetectMast(id) is better for reusability logic.)
                    // Note: self-invocation inside the same class bypasses AOP proxy for the inner call's transaction
                    // if called primarily. But here we are already in a Transactional method.
                    deleteAdmDetectMast(id);
                } catch (Exception e) {
                    log.error("Failed to auto-delete old data id: {}", id, e);
                }
            }
        }

        return admMapper.selectAdmPnuDetectMastList(reqEpno);
    }

    @Override
    public List<EntityAdmDetectMastExcn> getAdmDetectMastExcnList(String admDtctMstId) {
        return admMapper.selectAdmDetectMastExcnList(admDtctMstId);
    }

    @Override
    @Transactional
    public void deleteAdmDetectMast(String admDtctMstId) {
        // 1. Delete Exception Log
        admMapper.deleteAdmDetectMastExcnByMastId(admDtctMstId);
        // 2. Delete Mapping List
        admMapper.deleteAdmDetectMappingByMastId(admDtctMstId);
        // 3. Delete Upload List
        admMapper.deleteAdmUpldByMastId(admDtctMstId);
        // 4. Delete Master
        admMapper.deleteAdmPnuDetectMast(admDtctMstId);
    }
}
