package com.innopam.kcd.cdi.controller;

import java.util.HashMap;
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
import com.innopam.kcd.cdi.dto.DtoLrmMast;
import com.innopam.kcd.cdi.dto.DtoLrmPnu;
import com.innopam.kcd.cdi.entity.EntityLrmCont;
import com.innopam.kcd.cdi.entity.EntityLrmMast;
import com.innopam.kcd.cdi.service.ApiService;
import com.innopam.kcd.cdi.service.LrmService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/kcd/cdi")
public class LrmController {

    private final String apiBase = "/api/kcd/cdi";
    private final ApiService apiService;
    private final LrmService lrmService;

    // ====================================================================================================

    @ApiUsage(status = ApiUsageStatus.USED, summary = "지적도(LRM) 동기화 마스터 최신 1건 조회 - 동기화 완료 여부 확인용")
    @GetMapping({"/chn/lrm/mast"})
    public ResponseEntity<?> chnLrmMastSelect() {
        String apiId = "KCD_CDI_CHN_LRM_MAST_SELECT";
        String apiPath = String.format("GET %s%s", apiBase, "/chn/lrm/mast");
        String apiParam = "";
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", 1);
            List<EntityLrmMast> entities = lrmService.lrmMastSelect(params);
            DtoLrmMast latestLrmMast = null;
            if (entities != null && !entities.isEmpty()) {
                latestLrmMast = DtoLrmMast.fromEntity(entities.get(0));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", null, null);
            return ResponseEntity.ok(ApiResponseDto.success(latestLrmMast));
        } catch (Exception e) {
            log.error("Error in chnLrmMastSelect: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), null, null);
            return ResponseEntity.ok(ApiResponseDto.failure("Error occurred"));
        }
    }

    // ====================================================================================================

    @Operation(
        description = "위경도 좌표를 입력하면 해당 좌표가 속하는 필지의 PNU(지적) 정보와 폴리곤 경계를 반환합니다. 입력 좌표는 WGS84 (EPSG:4326) 기준입니다.\n\n"
            + "**실패 예시 1 — 해당 좌표에 필지 정보 없음 (lon=126.9780, lat=38.5665)**\n\n"
            + "```json\n{\"code\":901001,\"message\":\"해당 좌표에 대한 PNU 정보가 없습니다.\",\"success\":false,\"result\":null}\n```\n\n"
            + "**실패 예시 2 — 서버 오류 (lon=126.9780, lat=138.5665)**\n\n"
            + "```json\n{\"code\":400000,\"message\":\"Error occurred\",\"success\":false,\"result\":null}\n```"
    )
    @ApiUsage(status = ApiUsageStatus.USED, summary = "좌표 기반 PNU 조회 - 좌표가 들어오면 지적도 테이블을 조회해 PNU 반환")
    @GetMapping({"/lrm/pnu"})
    public ResponseEntity<?> lrmPnuSelectByCoordinate(
        @Parameter(description = "경도 (WGS84, EPSG:4326)", example = "126.9780") @RequestParam double lon,
        @Parameter(description = "위도 (WGS84, EPSG:4326)", example = "37.5665") @RequestParam double lat
    ) {
        String apiId = "KCD_CDI_LRM_PNU_SELECT_BY_COORDINATE";
        String apiPath = String.format("GET %s%s", apiBase, "/lrm/pnu");
        String apiParam = String.format("lon=%s&lat=%s", lon, lat);
        try {
            EntityLrmCont entity = lrmService.lrmPnuSelectByCoordinate(lon, lat);
            if (entity == null) {
                apiService.apiLogInsert(apiId, apiPath, apiParam, "1", "Not Found", null, null);
                return ResponseEntity.ok(ApiResponseDto.failure(CdiApiCode.ERR_DATA_NOT_FOUND.getCode(), "해당 좌표에 대한 PNU 정보가 없습니다."));
            }
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Success", null, null);
            return ResponseEntity.ok(ApiResponseDto.success(DtoLrmPnu.fromEntity(entity)));
        } catch (Exception e) {
            log.error("Error in lrmPnuSelectByCoordinate: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), null, null);
            return ResponseEntity.ok(ApiResponseDto.failure("Error occurred"));
        }
    }

    // ====================================================================================================
    // ====================================================================================================

    @ApiUsage(status = ApiUsageStatus.USED, summary = "지적도 동기화 버튼 클릭 시 동작하는 핵심 API (Oracle → PostgreSQL)")
    @PostMapping({"/chn/lrm/{lrmSyncYmd}/sync-from"})
    public ResponseEntity<?> chnLrmContSyncFrom(
        @PathVariable(required = true) String lrmSyncYmd,
        @RequestBody Map<String, Object> requestBody
    ) {
        String apiId = "KCD_CDI_CHN_LRM_CONT_SYNC_FROM";
        String apiPath = String.format("POST %s%s", apiBase, "/chn/lrm/{lrmSyncYmd}/sync-from");
        String apiParam = requestBody.toString();
        String reqEpno = (String) requestBody.get("reqEpno");
        if (reqEpno == null || reqEpno.trim().isEmpty()) {
            reqEpno = "000000";
        }
        String reqIp = (String) requestBody.get("reqIp");
        if (reqIp == null || reqIp.trim().isEmpty()) {
            reqIp = "127.0.0.1";
        }
        apiPath = apiPath.replace("{lrmSyncYmd}", lrmSyncYmd);
        try {
            lrmService.lrmContSyncFromAsync(lrmSyncYmd);
            log.info(apiPath + " : Async OK");
            apiService.apiLogInsert(apiId, apiPath, apiParam, "0", "Async Started", reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.success(0));
        } catch (Exception e) {
            log.error("Error in chnLrmContSyncFrom: " + e.getMessage());
            apiService.apiLogInsert(apiId, apiPath, apiParam, "1", e.getMessage(), reqEpno, reqIp);
            return ResponseEntity.ok(ApiResponseDto.failure("Error occurred"));
        }
    }

}
