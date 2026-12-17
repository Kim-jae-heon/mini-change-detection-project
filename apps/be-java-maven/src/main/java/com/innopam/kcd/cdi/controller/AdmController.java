package com.innopam.kcd.cdi.controller;


import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
import com.innopam.kcd.cdi.entity.EntityAdmPnuDetectMast;
import com.innopam.kcd.cdi.exception.CdiException;
import com.innopam.kcd.cdi.service.AdmService;
import com.innopam.kcd.cdi.service.ApiService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/kcd/cdi/adm")
public class AdmController {

    private final String apiBase = "/api/kcd/cdi/adm";
    private final ApiService apiService;
    private final AdmService admService;

    // 1.1 Regist PNU from Oracle & Create Master
    @ApiUsage(status = ApiUsageStatus.USED, summary = "Oracle 행정재산(대장) PNU를 등록하고 탐지 파이프라인을 자동 실행")
    @PostMapping("/regist/oracle")
    public ResponseEntity<?> registPnuFromOracle(
            @RequestBody EntityAdmPnuDetectMast param
    ) {
        String apiId = "KCD_CDI_ADM_REGIST_ORACLE";
        String apiPath = String.format("POST %s%s", apiBase, "/regist/oracle");
        String apiParam = param.toString();
        String reqEpno = "";
        String reqIp = "";
        try {
            String id = admService.registPnuFromOracle(param);
            // Return ID and initial list
            Map<String, Object> result = new HashMap<>();
            result.put("admDtctMstId", id);
            result.put("list", admService.getUploadList(id));

            // Log (Optional)
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", reqEpno, reqIp);

            return ResponseEntity.ok(ApiResponseDto.success(result));
        } catch (Exception e) {
            log.error("Oracle registration failed", e);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), "Failed: " + e.getMessage()));
        }
    }

    // 2. Run Detection
    // [미사용] 엑셀 업로드 기능 제거(커밋 88b4be0)에 따른 잔존물.
    //        Excel/Oracle 업로드 경로의 내부 스레드가 runDetection()을 직접 호출하므로 HTTP 엔드포인트로는 호출되지 않는다.
    @ApiUsage(status = ApiUsageStatus.UNUSED, summary = "[엑셀 업로드 잔존물] 탐지 실행 - 업로드된 PNU로 변화탐지 매핑. 엑셀 업로드 API 제거로 사용하지 않음")
    @PostMapping("/detect/run")
    public ResponseEntity<?> runDetection(
            @RequestBody EntityAdmPnuDetectMast param
    ) {
        String apiId = "KCD_CDI_ADM_RUN_DETECTION";
        String apiPath = String.format("POST %s%s", apiBase, "/detect/run");
        String apiParam = param.toString();
        String reqEpno = "";
        String reqIp = "";
        try {
            admService.runDetection(param);
            Map<String, Object> result = new HashMap<>();
            result.put("list", admService.getDetectionResult(param));
            apiService.apiLogInsert(apiId, apiPath,  apiParam, "0", "Success", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(result));
        } catch (Exception e) {
            log.error("Detection failed", e);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), "Failed: " + e.getMessage()));
        }
    }

    // 2.1 Get Detection Result List
    @ApiUsage(status = ApiUsageStatus.USED, summary = "행정재산 탐지 결과 목록 조회")
    @GetMapping("/detect/list/{admDtctMstId}")
    public ResponseEntity<?> getDetectionResultList(
            @PathVariable String admDtctMstId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        String apiId = "KCD_CDI_ADM_GET_DETECTION_LIST";
        String apiPath = String.format("GET %s%s", apiBase, "/detect/list/{admDtctMstId}");
        String apiParam = String.format("page=%d, size=%d", page, size);
        apiPath = apiPath.replace("{admDtctMstId}", admDtctMstId);
        try {
            EntityAdmPnuDetectMast param = EntityAdmPnuDetectMast.builder()
                .admDtctMstId(admDtctMstId)
                .build();
            Map<String, Object> result = admService.getDetectionResult(param, page, size);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", "", "");
            return ResponseEntity.ok(ApiResponseDto.success(result));
        } catch (Exception e) {
            log.error("Failed to get detection list", e);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), "", "");
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), "Failed: " + e.getMessage()));
        }
    }

    // 3. Download Result
    @ApiUsage(status = ApiUsageStatus.USED, summary = "행정재산 탐지 결과 엑셀 다운로드")
    @GetMapping("/download/result/{admDtctMstId}")
    public ResponseEntity<?> downloadResult(@PathVariable String admDtctMstId) {
        String apiId = "KCD_CDI_ADM_DOWNLOAD_RESULT_EXCEL";
        String apiPath = String.format("GET %s%s", apiBase, "/download/result/{admDtctMstId}");
        String apiParam = "";
        apiPath = apiPath.replace("{admDtctMstId}", admDtctMstId);
        try {
            byte[] bytes = admService.downloadResultExcel(admDtctMstId);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", "", "");
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"detection_result.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
        } catch (Exception e) {
            log.error("Download failed", e);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), "", "");
            return ResponseEntity.status(500).body("Failed");
        }
    }

    // List of uploaded files
    @ApiUsage(status = ApiUsageStatus.USED, summary = "행정재산 탐지 마스터 목록 조회")
    @GetMapping("/list")
    public ResponseEntity<?> getAdmList(
        @RequestParam(required = false, defaultValue = "guest") String reqEpno
    ) {
        return ResponseEntity.ok(ApiResponseDto.success(admService.getAdmDetectMastList(reqEpno)));
    }

    // List of execution status for a specific master
    @ApiUsage(status = ApiUsageStatus.USED, summary = "행정재산 탐지 단계별 진행 이력 조회")
    @GetMapping("/excn/list/{admDtctMstId}")
    public ResponseEntity<?> getAdmDetectMastExcnList(@PathVariable String admDtctMstId) {
        return ResponseEntity.ok(ApiResponseDto.success(admService.getAdmDetectMastExcnList(admDtctMstId)));
    }

    // Delete Master
    @ApiUsage(status = ApiUsageStatus.USED, summary = "행정재산 탐지 마스터 및 관련 데이터 삭제")
    @PostMapping("/delete/{admDtctMstId}")
    public ResponseEntity<?> deleteAdmDetectMast(@PathVariable String admDtctMstId) {
        String apiId = "KCD_CDI_ADM_DELETE_MASTER";
        String apiPath = String.format("POST %s%s", apiBase, "/delete/" + admDtctMstId);
        String apiParam = "";
        try {
            admService.deleteAdmDetectMast(admDtctMstId);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", "", "");
            return ResponseEntity.ok(ApiResponseDto.success("Success"));
        } catch (Exception e) {
            log.error("Delete failed", e);
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), "", "");
            return ResponseEntity.ok(ApiResponseDto.failure(e instanceof CdiException ? ((CdiException)e).getCode() : CdiApiCode.ERR_UNKNOWN.getCode(), "Failed: " + e.getMessage()));
        }
    }
}
