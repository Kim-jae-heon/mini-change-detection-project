package com.innopam.kcd.cdi.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
import com.innopam.kcd.cdi.dto.DtoRlbChnDetectList;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectList;
import com.innopam.kcd.cdi.exception.CdiException;
import com.innopam.kcd.cdi.service.ApiService;
import com.innopam.kcd.cdi.service.RlxService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/kcd/cdi")
public class RlxController {

    private final String apiBase = "/api/kcd/cdi";
    private final ApiService apiService;
    private final RlxService rlxService;
    private final ChnDetectConfig chnDetectConfig;

    @ApiUsage(status = ApiUsageStatus.USED, summary = "탐지 ID 기준 적합여부(RLB) 이력 목록 조회")
    @GetMapping("/rlb/dtct/{chnDtctId}")
    public ResponseEntity<?> chnRlbChnDetectListfromPg(
        @PathVariable String chnDtctId,
        @RequestParam(required = false) String yyyymmdd,
        @RequestParam(required = true) String reqEpno,
        @RequestParam(required = true) String reqIp
    ) {
        String apiId = "KCD_CDI_RLB_DTCT_LIST_BY_UUID";
        String apiPath = String.format("GET %s%s", apiBase, "/rlb/dtct/{chnDtctId}");
        String apiParam = "";
        if ((reqEpno == null || reqEpno.isEmpty()) && (reqIp == null || reqIp.isEmpty())) {
            apiService.apiLogInsert(apiId, apiPath, apiParam, "-1", "empty epno or ip", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_BAD_REQUEST.getCode(), "empty epno or ip"));
        }
        apiPath = apiPath.replace("{chnDtctId}", chnDtctId);
        try {
            List<EntityRlbChnDetectList> entities = rlxService.chnRlbChnDetectListfromPg(chnDtctId, yyyymmdd, reqEpno, reqIp);
            List<DtoRlbChnDetectList> dtos = new ArrayList<>();
            for (EntityRlbChnDetectList entity : entities) {
                dtos.add(DtoRlbChnDetectList.fromEntity(entity));
            }
            return ResponseEntity.ok(ApiResponseDto.success(dtos));
        } catch (Exception e) {
            log.error("Error in chnRlbChnDetectListfromPg: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), null, null);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.USED, summary = "탐지 객체 단건 기준 적합여부 상세 조회")
    @GetMapping("/rlb/objt/{chnDtctObjtId}")
    public ResponseEntity<?> chnRlbChnDetectListFromPgByObjtId(
        @PathVariable String chnDtctObjtId,
        @RequestParam(required = true) String reqEpno,
        @RequestParam(required = true) String reqIp
    ) {
        String apiId = "KCD_CDI_RLB_DTCT_LIST_BY_OBJT_ID";
        String apiPath = String.format("GET %s%s", apiBase, "/rlb/objt/{chnDtctObjtId}");
        String apiParam = "";
        if ((reqEpno == null || reqEpno.isEmpty()) && (reqIp == null || reqIp.isEmpty())) {
            apiService.apiLogInsert(apiId, apiPath, apiParam, "-1", "empty epno or ip", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_BAD_REQUEST.getCode(), "empty epno or ip"));
        }
        apiPath = apiPath.replace("{chnDtctObjtId}", chnDtctObjtId);
        try {
            EntityRlbChnDetectList entity = rlxService.chnRlbChnDetectListFromPgByObjtId(chnDtctObjtId, reqEpno, reqIp);
            if (entity == null) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Not Found", null, null);
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_NOT_FOUND.getCode(), CdiApiCode.ERR_DATA_NOT_FOUND.getMsg()));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", null, null);
            return ResponseEntity.ok(ApiResponseDto.success(DtoRlbChnDetectList.fromEntity(entity)));
        } catch (Exception e) {
            log.error("Error in chnRlbChnDetectListFromPgByObjtId: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), null, null);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.USED, summary = "탐지 객체 라벨(적합여부) 수정 - PostgreSQL 및 Oracle 즉시 반영")
    @PostMapping("/rlb/objt/{chnDtctObjtId}/lbl/{lblYn}")
    public ResponseEntity<?> updateRlbChnDetectListLblYn(
        @PathVariable String chnDtctObjtId,
        @PathVariable String lblYn,
        @RequestBody Map<String, String> params
    ) {
        String apiId = "KCD_CDI_RLB_UPDATE_DETECT_LIST_LBL_YN";
        String apiPath = String.format("POST %s%s", apiBase, "/rlb/objt/{chnDtctObjtId}/lbl/{lblYn}");
        String apiParam = params.toString();
        apiPath = apiPath.replace("{chnDtctObjtId}", chnDtctObjtId);
        apiPath = apiPath.replace("{lblYn}", lblYn);
        String reqEpno = params.get("reqEpno");
        String reqIp = params.get("reqIp");
        try {
            EntityRlbChnDetectList result = rlxService.updateRlbChnDetectListLblYn(chnDtctObjtId, lblYn, reqEpno, reqIp);
            if (result == null) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Not Found", reqEpno, reqIp);
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_NOT_FOUND.getCode(), CdiApiCode.ERR_DATA_NOT_FOUND.getMsg()));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(DtoRlbChnDetectList.fromEntity(result)));
        } catch (Exception e) {
            log.error("Error in updateRlbChnDetectListLblYn: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }


    @ApiUsage(status = ApiUsageStatus.USED, summary = "스케줄러가 동기화한 '변화없음' 판정 데이터 조회")
    @GetMapping("/rlb/dtct/no-change/{chnDtctId}")
    public ResponseEntity<?> getRlbChnDetectListNoChangeByChnDtctId(
        @PathVariable String chnDtctId,
        @RequestParam(required = false) String yyyymmdd,
        @RequestParam(required = true) String reqEpno,
        @RequestParam(required = true) String reqIp
    ) {
        String apiId = "KCD_CDI_RLB_DTCT_LIST_NO_CHANGE";
        String apiPath = String.format("GET %s%s", apiBase, "/rlb/dtct/no-change/{chnDtctId}");
        String apiParam = String.format("chnDtctId: %s, yyyymmdd: %s, reqEpno: %s, reqIp: %s", chnDtctId, yyyymmdd, reqEpno, reqIp);
        if ((reqEpno == null || reqEpno.isEmpty()) && (reqIp == null || reqIp.isEmpty())) {
            apiService.apiLogInsert(apiId, apiPath, apiParam, "-1", "empty epno or ip", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_BAD_REQUEST.getCode(), "empty epno or ip"));
        }
        apiPath = apiPath.replace("{chnDtctId}", chnDtctId);
        try {
            List<EntityRlbChnDetectList> entities = rlxService.getRlbChnDetectListNoChangeByChnDtctId(chnDtctId, yyyymmdd, reqEpno, reqIp);
            if (entities != null && !entities.isEmpty()) {
                List<DtoRlbChnDetectList> dtos = new ArrayList<>();
                for (EntityRlbChnDetectList entity : entities) {
                    dtos.add(DtoRlbChnDetectList.fromEntity(entity));
                }
                return ResponseEntity.ok(ApiResponseDto.success(dtos));
            }
            return ResponseEntity.ok(ApiResponseDto.success(null));
        } catch (Exception e) {
            log.error("Error in getRlbChnDetectListNoChangeByChnDtctId: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    @ApiUsage(status = ApiUsageStatus.UNUSED, summary = "변화없음 판정 라벨 수정 (PNU 기준)")
    @PostMapping("/rlb/dtct/no-change/{pnu_chnDtctId}/lbl/{lblYn}")
    public ResponseEntity<?> updateRlbChnDetectNoChangeLblYn(
        @PathVariable String pnu_chnDtctId,
        @PathVariable String lblYn,
        @RequestBody Map<String, String> params
    ) {
        String apiId = "KCD_CDI_RLB_UPDATE_NO_CHANGE_LBL_YN";
        String apiPath = String.format("POST %s%s", apiBase, "/rlb/dtct/no-change/{pnu_chnDtctId}/lbl/{lblYn}");
        String apiParam = params.toString();
        apiPath = apiPath.replace("{pnu_chnDtctId}", pnu_chnDtctId);
        apiPath = apiPath.replace("{lblYn}", lblYn);
        String reqEpno = params.get("reqEpno") != null ? params.get("reqEpno") : chnDetectConfig.getSystemEpno();
        String reqIp = params.get("reqIp") != null ? params.get("reqIp") : chnDetectConfig.getSystemIp();
        try {
            EntityRlbChnDetectList result = rlxService.updateRlbChnDetectNoChangeLblYn(pnu_chnDtctId, lblYn, reqEpno, reqIp);
            if (result == null) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Not Found", reqEpno, reqIp);
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_NOT_FOUND.getCode(), CdiApiCode.ERR_DATA_NOT_FOUND.getMsg()));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(DtoRlbChnDetectList.fromEntity(result)));
        } catch (Exception e) {
            log.error("Error in updateRlbChnDetectNoChangeLblYn: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

    /**
     * 변화없음 라벨여부 갱신 (대장번호 기준). {ldgno_chnDtctId} = "{ldgno}_{chnDtctId}"
     * 기존 pnu 기준 API(/rlb/dtct/no-change/{pnu_chnDtctId}/lbl/{lblYn}) 와 동일한 입출력이며 대상 키만 ldgno 이다.
     */
    @ApiUsage(status = ApiUsageStatus.USED, summary = "변화없음 판정 라벨 수정 (대장번호 기준)")
    @PostMapping("/rlb/dtct/no-change/ldgno/{ldgno_chnDtctId}/lbl/{lblYn}")
    public ResponseEntity<?> updateRlbChnDetectNoChangeLblYnByLdgno(
        @PathVariable String ldgno_chnDtctId,
        @PathVariable String lblYn,
        @RequestBody Map<String, String> params
    ) {
        String apiId = "KCD_CDI_RLB_UPDATE_NO_CHANGE_LBL_YN_BY_LDGNO";
        String apiPath = String.format("POST %s%s", apiBase, "/rlb/dtct/no-change/ldgno/{ldgno_chnDtctId}/lbl/{lblYn}");
        String apiParam = params.toString();
        apiPath = apiPath.replace("{ldgno_chnDtctId}", ldgno_chnDtctId);
        apiPath = apiPath.replace("{lblYn}", lblYn);
        String reqEpno = params.get("reqEpno") != null ? params.get("reqEpno") : chnDetectConfig.getSystemEpno();
        String reqIp = params.get("reqIp") != null ? params.get("reqIp") : chnDetectConfig.getSystemIp();
        try {
            EntityRlbChnDetectList result = rlxService.updateRlbChnDetectNoChangeLblYnByLdgno(ldgno_chnDtctId, lblYn, reqEpno, reqIp);
            if (result == null) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Not Found", reqEpno, reqIp);
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_NOT_FOUND.getCode(), CdiApiCode.ERR_DATA_NOT_FOUND.getMsg()));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(DtoRlbChnDetectList.fromEntity(result)));
        } catch (Exception e) {
            log.error("Error in updateRlbChnDetectNoChangeLblYnByLdgno: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), e.getMessage()));
        }
    }

}
