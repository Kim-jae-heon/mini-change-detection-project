package com.innopam.kcd.cdi.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.innopam.appmain.swagger.ApiUsage;
import com.innopam.appmain.swagger.ApiUsageStatus;
import com.innopam.common.dto.ApiResponseDto;
import com.innopam.kcd.cdi.config.CdiApiCode;
import com.innopam.kcd.cdi.config.ChnDetectConfig;
import com.innopam.kcd.cdi.dto.DtoChnDetectCont;
import com.innopam.kcd.cdi.dto.DtoChnDetectMast;
import com.innopam.kcd.cdi.dto.DtoPnuDetectMpng;
import com.innopam.kcd.cdi.entity.EntityChnDetectCont;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.entity.EntityLrmMast;
import com.innopam.kcd.cdi.entity.EntityPnuDetectMpng;
import com.innopam.kcd.cdi.exception.CdiException;
import com.innopam.kcd.cdi.mapper.postgres.ChnMapper;
import com.innopam.kcd.cdi.service.ApiService;
import com.innopam.kcd.cdi.service.ChnService;
import com.innopam.kcd.cdi.service.LrmService;
import com.innopam.kcd.cdi.service.PnuService;
import com.innopam.kcd.cdi.service.RlxService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/kcd/cdi")
public class ChnController {

    private final String apiBase = "/api/kcd/cdi";
    private final ChnDetectConfig chnDetectConfig;
    private final ChnMapper chnMapper;
    private final ApiService apiService;
    private final ChnService chnService;
    private final LrmService lrmService;
    private final PnuService pnuService;
    private final RlxService rlxService;

    // ====================================================================================================
    // chnDetectMastSelect, chnDetectMastSelectLatest → YagniChnController
    // chnDetectMastDeletePath, chnDetectMastRemoveByChnDtctId, chnDetectMastRemovePath → YagniChnController
    // ====================================================================================================

    @ApiUsage(status = ApiUsageStatus.USED, summary = "변화탐지 마스터 목록/단건 조회 (UUID·연도·순번 필터)")
    @GetMapping({"/chn/mast", "/chn/mast/{chnDtctId}"})
    public ResponseEntity<?> chnDetectMastSelectByUuid(
        @PathVariable(required = false) String chnDtctId,
        @RequestParam(required = false) String cprsYr,
        @RequestParam(required = false) String crtrYr,
        @RequestParam(required = false) String chnDtctSno,
        @RequestParam(required = false) String reqEpno,
        @RequestParam(required = false) String reqIp
    ) {
        String apiId = "KCD_CDI_CHN_DETECT_MAST_SELECT";
        String apiPath = String.format("GET %s%s", apiBase, "/chn/mast/list/{chnDtctId}");
        String apiParam = String.format("chnDtctId=%s, cprsYr=%s, crtrYr=%s, chnDtctSno=%s", chnDtctId, cprsYr, crtrYr, chnDtctSno);
        apiPath = apiPath.replace("{chnDtctId}", chnDtctId != null ? chnDtctId : "all");
        String chnDtctMstId = null;
        if (chnDtctId != null && !chnDtctId.isEmpty()) {
            chnDtctMstId = chnMapper.getChnDtctMstId(chnDtctId, cprsYr, crtrYr, chnDtctSno);
        } else if (cprsYr != null && !cprsYr.isEmpty() && crtrYr != null && !crtrYr.isEmpty()
            && chnDtctSno != null && !chnDtctSno.isEmpty()) {
            chnDtctMstId = chnMapper.getChnDtctMstId(null, cprsYr, crtrYr, chnDtctSno);
        }
        try {
            List<EntityChnDetectMast> entities = chnService.chnDetectMastSelect(chnDtctMstId, cprsYr, crtrYr, chnDtctSno);
            List<DtoChnDetectMast> dtos = new ArrayList<>();
            for (EntityChnDetectMast entity : entities) {
                dtos.add(DtoChnDetectMast.fromEntity(entity));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(dtos));
        } catch (Exception e) {
            log.error("Error in chnDetectMastSelectByUuid: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    // ====================================================================================================

    /**
     * 국유재산변화탐지마스터정보 등록 처리
     * @param dtoRequest
     * @return
     */
    @ApiUsage(status = ApiUsageStatus.EXTERNAL, summary = "변화탐지 등록 및 5단계 파이프라인 자동 실행 (READY→LOAD→MPNG→NAT_PROP→DONE)")
    @PostMapping({"/chn/mast/regist"})
    public ResponseEntity<?> chnDetectMastRegist(
        @RequestBody(required = true) DtoChnDetectMast dtoRequest
    ) {
        String apiId = "KCD_CDI_CHN_DETECT_MAST_REGIST";
        String apiPath = String.format("POST %s%s", apiBase, "/chn/mast/regist");
        String apiParam = dtoRequest.toString();
        try {
            // 필수 파라미터 검증 (Validation)
            List<String> missingParams = new ArrayList<>();
            if (dtoRequest.getReqEpno() == null || dtoRequest.getReqEpno().isEmpty()) missingParams.add("reqEpno");
            if (dtoRequest.getReqIp() == null || dtoRequest.getReqIp().isEmpty()) missingParams.add("reqIp");
            if (dtoRequest.getPathNm() == null || dtoRequest.getPathNm().isEmpty()) missingParams.add("pathNm");
            if (dtoRequest.getChnDtctId() == null || dtoRequest.getChnDtctId().isEmpty()) missingParams.add("chnDtctId");
            if (dtoRequest.getCprsYr() == null || dtoRequest.getCprsYr().isEmpty()) missingParams.add("cprsYr");
            if (dtoRequest.getCrtrYr() == null || dtoRequest.getCrtrYr().isEmpty()) missingParams.add("crtrYr");
            if (dtoRequest.getChnDtctSno() == null || dtoRequest.getChnDtctSno().isEmpty()) missingParams.add("chnDtctSno");

            if (!Boolean.TRUE.equals(dtoRequest.getIsNationwide())) {
                if (dtoRequest.getPrevChnDtctId() == null || dtoRequest.getPrevChnDtctId().isEmpty()) {
                    missingParams.add("prevChnDtctId");
                }
                if (dtoRequest.getChnDtctSno() != null && !dtoRequest.getChnDtctSno().isEmpty()) {
                    try {
                        Integer.parseInt(dtoRequest.getChnDtctSno());
                    } catch (NumberFormatException e) {
                        missingParams.add("chnDtctSno (invalid format)");
                    }
                }
            }

            if (!missingParams.isEmpty()) {
                String errMsg = "Required parameters are missing: " + String.join(", ", missingParams);
                apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_BAD_REQUEST.getCode(), errMsg));
            }

            if (dtoRequest.getPrevChnDtctId() != null && !dtoRequest.getPrevChnDtctId().isEmpty()) {
                Map<String, Object> prevParams = new HashMap<>();
                prevParams.put("cprsYr", dtoRequest.getCprsYr());
                prevParams.put("crtrYr", dtoRequest.getCrtrYr());
                String latestChnDtctId = chnMapper.getLatestActiveChnDtctId(prevParams);
                if (!dtoRequest.getPrevChnDtctId().equals(latestChnDtctId)) {
                    String errMsg = "Invalid prevChnDtctId: Must match the latest non-deleted round for the same cprsYr/crtrYr.";
                    apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                    return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_BAD_REQUEST.getCode(), errMsg));
                }
            }

            // Sync status check (LrmMast)
            Map<String, Object> lrmParams = new HashMap<>();
            lrmParams.put("limit", 1);
            List<EntityLrmMast> lrmEntities = lrmService.lrmMastSelect(lrmParams);
            if (lrmEntities != null && !lrmEntities.isEmpty()) {
                EntityLrmMast latestLrm = lrmEntities.get(0);
                if ("RUNNING".equals(latestLrm.getSyncStatus())) {
                    String errMsg = "Invalid syncStatus: Previous LRM sync is still RUNNING. Please execute after completion.";
                    apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                    return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_INTERNAL_LOGIC.getCode(), errMsg));
                } else if ("ERROR".equals(latestLrm.getSyncStatus())) {
                    String errMsg = "Invalid syncStatus: Previous LRM sync resulted in an ERROR status. Please click the sync button to retry.";
                    apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                    return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_INTERNAL_LOGIC.getCode(), errMsg));
                }
            }

            EntityChnDetectMast entityRequest = DtoChnDetectMast.toEntity(dtoRequest);
            String existingMstIdByUuid = chnMapper.getChnDtctMstId(entityRequest.getChnDtctId(), null, null, null);
            if (existingMstIdByUuid != null && !existingMstIdByUuid.isEmpty()) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "1", "Already exists (chnDtctId)", dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_DUPLICATE.getCode(), CdiApiCode.ERR_DATA_DUPLICATE.getMsg()+" (chnDtctId)"));
            }

            String existingMstIdByInfo = chnMapper.getChnDtctMstId(null, entityRequest.getCprsYr(), entityRequest.getCrtrYr(), entityRequest.getChnDtctSno());
            if (existingMstIdByInfo != null && !existingMstIdByInfo.isEmpty()) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "1", "Already exists (cprsYr/crtrYr/chnDtctSno)", dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_DUPLICATE.getCode(), CdiApiCode.ERR_DATA_DUPLICATE.getMsg()+" (cprsYr/crtrYr/chnDtctSno)"));
            }
            EntityChnDetectMast entity = chnService.chnDetectMastRegist(entityRequest);

            String chnDtctMstId = entity.getChnDtctMstId();
            String sysPathNm = chnDetectConfig.getSysPath(entity.getPathNm());
            File dir = new File(sysPathNm);

            // 1. Directory exists check
            if (!dir.exists() || !dir.isDirectory() || dir.listFiles() == null) {
                String errMsg = "File path not found or invalid: " + sysPathNm;
                if (errMsg.length() > 900) {
                    errMsg = errMsg.substring(0, 900);
                }
                try {
                    chnService.chnDetectMastRemove(chnDtctMstId);
                } catch (Exception rollbackEx) {
                    log.error("Failed to rollback mst data: {}", rollbackEx.getMessage());
                }
                apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_FILE_NOT_FOUND.getCode(), errMsg));
            }

            DtoChnDetectMast dto = DtoChnDetectMast.fromEntity(entity);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", dtoRequest.getReqEpno(), dtoRequest.getReqIp());
            new Thread(() -> {
                String reqEpno = dtoRequest.getReqEpno();
                String reqIp = dtoRequest.getReqIp();
                try {
                    chnService.chnDetectMastExcnStepAll(chnDtctMstId, entityRequest.getChnDtctId(), reqEpno, reqIp);
                } catch (Exception e) {
                    String errCd = (e instanceof CdiException)
                        ? String.valueOf(((CdiException) e).getCode())
                        : String.valueOf(CdiApiCode.ERR_UNKNOWN.getCode());
                    String errMsg = (e.getMessage() != null) ? e.getMessage() : e.toString();

                    if (e instanceof DataAccessException) {
                        errCd = String.valueOf(CdiApiCode.ERR_DB.getCode());
                        String dbInfo = (errMsg.contains("Oracle")) ? "Oracle" : "PostgreSQL";
                        errMsg = "Database Error (" + dbInfo + "): " + errMsg;
                    }

                    log.error("Async chnDetectMastExcnStepAll failed: chnDtctMstId={}", chnDtctMstId, e);
                    if (errMsg.length() > 900) {
                        errMsg = errMsg.substring(0, 900);
                    }
                    chnService.chnDetectMastExcnInsertError(chnDtctMstId, errCd, errMsg);
                }
                // rlxService.rlxDetectExcnAll();
            }).start();
            log.info(apiPath + " : " + dto.toString() + " called.");
            return ResponseEntity.ok(ApiResponseDto.success(dto));
        } catch (DataAccessException e) {
            String dbInfo = (e.getMessage() != null && e.getMessage().contains("Oracle")) ? "Oracle" : "PostgreSQL";
            String errMsg = "Database Error (" + dbInfo + "): " + e.getMessage();
            if (errMsg.length() > 900) errMsg = errMsg.substring(0, 900);
            log.error(errMsg);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
            return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DB.getCode(), errMsg));
        } catch (Exception e) {
            String errMsg = e.getMessage() != null ? e.getMessage() : e.toString();
            if (errMsg.length() > 900) errMsg = errMsg.substring(0, 900);
            log.error("Error in chnDetectMastRegist: " + errMsg);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", errMsg, dtoRequest.getReqEpno(), dtoRequest.getReqIp());
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), errMsg));
        }
    }

    @ApiUsage(status = ApiUsageStatus.USED, summary = "변화탐지 마스터 및 연쇄 데이터 완전 삭제")
    @PostMapping({"/chn/mast/remove"})
    public ResponseEntity<?> chnDetectMastRemove(
        @RequestBody(required = true) DtoChnDetectMast dtoRequest
    ) {
        String apiId = "KCD_CDI_CHN_DETECT_MAST_REMOVE";
        String apiPath = String.format("POST %s%s", apiBase, "/chn/mast/remove");
        String apiParam = dtoRequest.toString();
        String reqEpno = dtoRequest.getReqEpno();
        String reqIp = dtoRequest.getReqIp();
        try {
            String chnDtctMstId = dtoRequest.getChnDtctMstId();
            if ((chnDtctMstId == null || chnDtctMstId.isEmpty()) && dtoRequest.getChnDtctId() != null
                && !dtoRequest.getChnDtctId().isEmpty()) {
                chnDtctMstId = chnMapper.getChnDtctMstId(dtoRequest.getChnDtctId(), null, null, null);
            }
            if (chnDtctMstId == null || chnDtctMstId.isEmpty()) {
                if (dtoRequest.getCprsYr() != null && !dtoRequest.getCprsYr().isEmpty()
                    && dtoRequest.getCrtrYr() != null && !dtoRequest.getCrtrYr().isEmpty()
                    && dtoRequest.getChnDtctSno() != null && !dtoRequest.getChnDtctSno().isEmpty()) {
                    chnDtctMstId = chnMapper.getChnDtctMstId(null, dtoRequest.getCprsYr(), dtoRequest.getCrtrYr(), dtoRequest.getChnDtctSno());
                }
            }
            boolean ret = chnService.chnDetectMastRemove(chnDtctMstId);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            log.info(apiPath + " : " + dtoRequest.toString() + " called.");
            return ResponseEntity.ok(ApiResponseDto.success(ret));
        } catch (Exception e) {
            log.error("Error in chnDetectMastRemove: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.USED, summary = "변화탐지 객체(도형) 목록 및 PNU 매핑 결과 조회")
    @GetMapping({"/chn/cont/{chnDtctId}", "/chn/cont/{chnDtctId}/objt/{chnDtctObjtId}"})
    public ResponseEntity<?> chnDetectContSelectByUuid(
        @PathVariable(required = false) String chnDtctId,
        @PathVariable(required = false) String chnDtctObjtId,
        @RequestParam(required = false, defaultValue = "0") Integer pageIndex,
        @RequestParam(required = false, defaultValue = "10") Integer pageSize,
        @RequestParam(required = false) String reqEpno,
        @RequestParam(required = false) String reqIp
    ) {
        String apiId = "KCD_CDI_CHN_DETECT_CONT_SELECT";
        String apiPath = String.format("GET %s%s", apiBase, "/chn/cont/{chnDtctId}/objt/{chnDtctObjtId}");
        String apiParam = String.format("chnDtctId=%s, chnDtctObjtId=%s, pageIndex=%d, pageSize=%d", chnDtctId, chnDtctObjtId, pageIndex, pageSize);
        apiPath = apiPath.replace("{chnDtctId}", chnDtctId != null ? chnDtctId : "all");
        apiPath = apiPath.replace("{chnDtctObjtId}", chnDtctObjtId != null ? chnDtctObjtId : "all");
        try {
            List<EntityChnDetectCont> entities = new ArrayList<>();
            switch (1) {
            case 1:
                if (pageIndex != null && pageSize != null) {
                    apiPath += String.format("?pageIndex=%d&pageSize=%d", pageIndex, pageSize);
                    entities = chnService.chnDetectContSelectByUuidIncludePnu(chnDtctId, chnDtctObjtId, pageIndex, pageSize);
                    break;
                }
                break;
            }
            List<DtoChnDetectCont> dtos = new ArrayList<>();
            for (EntityChnDetectCont entity : entities) {
                dtos.add(DtoChnDetectCont.fromEntity(entity));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(dtos));
        } catch (Exception e) {
            log.error("Error in chnDetectContSelectByUuid: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.USED, summary = "변화탐지 5단계 진행 중 매핑된 PNU 조회")
    @GetMapping({"/chn/pnu/{chnDtctId}/objt/{chnDtctObjtId}"})
    public ResponseEntity<?> pnuDetectMpngSelectByObjtId(
        @PathVariable(required = false) String chnDtctId,
        @PathVariable(required = false) String chnDtctObjtId,
        @RequestParam(required = false) String reqEpno,
        @RequestParam(required = false) String reqIp
    ) {
        String apiId = "KCD_CDI_PNU_DETECT_MPNG_SELECT_BY_UUID_OBJT_ID";
        String apiPath = String.format("GET %s%s", apiBase, "/chn/pnu/{chnDtctId}/objt/{chnDtctObjtId}");
        String apiParam = String.format("chnDtctId=%s, chnDtctObjtId=%s", chnDtctId, chnDtctObjtId);
        apiPath = apiPath.replace("{chnDtctId}", chnDtctId != null ? chnDtctId : "all");
        apiPath = apiPath.replace("{chnDtctObjtId}", chnDtctObjtId);
        try {
            List<EntityPnuDetectMpng> entities = pnuService.pnuDetectMpngSelectByUuidObjtId(chnDtctId, chnDtctObjtId);
            List<DtoPnuDetectMpng> dtos = new ArrayList<>();
            for (EntityPnuDetectMpng entity : entities) {
                dtos.add(DtoPnuDetectMpng.fromEntity(entity));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(dtos));
        } catch (Exception e) {
            log.error("Error in pnuDetectMpngSelectByObjtId: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.USED, summary = "특정 PNU와 교차하는 변화탐지 객체 목록 조회")
    @GetMapping("/chn/cont/{chnDtctId}/pnu/{pnu}")
    public ResponseEntity<?> chnDetectContSelectByUuidPnu(
        @PathVariable(required = true) String chnDtctId,
        @PathVariable(required = true) String pnu,
        @RequestParam(required = false) String reqEpno,
        @RequestParam(required = false) String reqIp
    ) {
        String apiId = "KCD_CDI_CHN_DETECT_CONT_SELECT_BY_UUID_PNU";
        String apiPath = String.format("GET %s%s", apiBase, "/chn/cont/list/{chnDtctId}/pnu/{pnu}");
        String apiParam = String.format("chnDtctId=%s, pnu=%s", chnDtctId, pnu);
        if (chnDtctId == null || chnDtctId.isEmpty()) {
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success (empty chnDtctId)", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(new ArrayList<DtoChnDetectCont>()));
        }
        if (pnu == null || pnu.isEmpty()) {
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success (empty pnu)", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(new ArrayList<DtoChnDetectCont>()));
        }
        apiPath = apiPath.replace("{chnDtctId}", chnDtctId);
        apiPath = apiPath.replace("{pnu}", pnu);
        try {
            String chnDtctMstId = chnMapper.getChnDtctMstId(chnDtctId, null, null, null);
            List<EntityChnDetectCont> entities = chnService.chnDetectContSelectByPnu(chnDtctMstId, pnu);
            List<DtoChnDetectCont> dtos = new ArrayList<>();
            for (EntityChnDetectCont entity : entities) {
                dtos.add(DtoChnDetectCont.fromEntity(entity));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(dtos));
        } catch (Exception e) {
            log.error("Error in chnDetectContSelectByUuidPnu: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.UNUSED, summary = "변화탐지 회차별 건수 요약 조회")
    @GetMapping("/chn/mast/count/{chnDtctId}")
    public ResponseEntity<?> chnDetectMastCountSelectByUuid(
        @PathVariable String chnDtctId,
        @RequestParam(required = false) String reqEpno,
        @RequestParam(required = false) String reqIp
    ) {
        String apiId = "KCD_CDI_CHN_DETECT_MAST_COUNT_SELECT";
        String apiPath = String.format("GET %s/chn/mast/count/%s", apiBase, chnDtctId);
        String apiParam = String.format("chnDtctId=%s", chnDtctId);
        try {
            String chnDtctMstId = chnMapper.getChnDtctMstId(chnDtctId, null, null, null);
            EntityChnDetectMast entity = chnService.chnDetectMastGet(chnDtctMstId);
            Map<String, Object> counts = new HashMap<>();
            if (entity != null) {
                counts.put("chnDtctCnt", entity.getChnDtctCnt());
                counts.put("rlbDtctCnt", entity.getRlbDtctCnt());
                counts.put("pnuMpngCnt", entity.getPnuMpngCnt());
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(counts));
        } catch (Exception e) {
            log.error("Error in chnDetectMastCountSelectByUuid: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    // ====================================================================================================
    // ====================================================================================================

    @ApiUsage(status = ApiUsageStatus.USED, summary = "탐지 결과 산출용 NFS 데이터셋 디렉터리 목록 조회")
    @GetMapping("/kamco-nfs/dataset/export")
    public ResponseEntity<?> kamcoNfsDatasetExport() {
        String apiId = "KCD_CDI_KAMCO_NFS_DATASET_EXPORT";
        String apiPath = String.format("GET %s%s", apiBase, "/kamco-nfs/dataset/export");
        String apiParam = "";
        try {
            List<String> dirnames = new ArrayList<>();
            String exportPath = ChnDetectConfig.CHN_DETECT_RESULT_DIRECTORY;
            String sysExportPath = chnDetectConfig.getSysPath(exportPath);
            File export = new File(sysExportPath);
            if (export != null) {
                File[] files = export.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isDirectory()) {
                            String pathNm = exportPath + "/" + file.getName();
                            dirnames.add(pathNm);
                        }
                    }
                }
            }
            return ResponseEntity.ok(ApiResponseDto.success(dirnames));
        } catch (Exception e) {
            log.error("Error in kamcoNfsDatasetExport: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), null, null);
            return ResponseEntity.ok(ApiResponseDto.failure("Error occurred"));
        }
    }

}
