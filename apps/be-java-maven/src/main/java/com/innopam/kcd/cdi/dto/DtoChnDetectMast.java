package com.innopam.kcd.cdi.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoChnDetectMast {

    private String chnDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String chnDtctCnt;
    private String rlbDtctCnt;
    private String pnuMpngCnt;
    private String lrmSyncYmd;
    private String pathNm;
    private List< DtoChnDetectMastExcn> excnList;
    private String excnStepCd;
    private String excnStep;
    private String excnPgrt;
    private String excnBngnDt;
    private String excnEndDt;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;

    @JsonProperty("isNationwide")
    private Boolean isNationwide;
    private String prevChnDtctId;
    private List<String> failures;
    //
    private String reqEpno;
    private String reqIp;

    public static DtoChnDetectMast fromEntity(EntityChnDetectMast entity) {
        DtoChnDetectMast dto = DtoChnDetectMast.builder()
                .chnDtctMstId(entity.getChnDtctMstId())
                .cprsYr(entity.getCprsYr())
                .crtrYr(entity.getCrtrYr())
                .chnDtctSno(entity.getChnDtctSno())
                .chnDtctId(entity.getChnDtctId())
                .chnDtctCnt(entity.getChnDtctCnt())
                .rlbDtctCnt(entity.getRlbDtctCnt())
                .pnuMpngCnt(entity.getPnuMpngCnt())
                .lrmSyncYmd(entity.getLrmSyncYmd())
                .pathNm(entity.getPathNm())
                .isNationwide(entity.getIsNationwide())
                .prevChnDtctId(entity.getPrevChnDtctId())
                .failures(entity.getFailures())
                .rmk(entity.getRmk())
                .crtDt(entity.getCrtDt())
                .crtEpno(entity.getCrtEpno())
                .crtIp(entity.getCrtIp())
                .chgDt(entity.getChgDt())
                .chgEpno(entity.getChgEpno())
                .chgIp(entity.getChgIp())
                .delYn(entity.getDelYn())
                .build();
        List<DtoChnDetectMastExcn> excnDtos = new ArrayList<>();
        if (entity.getExcnList() != null) {
            for (var excnEntity : entity.getExcnList()) {
                excnDtos.add(DtoChnDetectMastExcn.fromEntity(excnEntity));
            }
            DtoChnDetectMastExcn excn = excnDtos.get(0);
            if (excn != null) {
                dto.setExcnStepCd(excn.getExcnStepCd());
                dto.setExcnStep(excn.getExcnStep());
                dto.setExcnPgrt(excn.getExcnPgrt());
                dto.setExcnBngnDt(excn.getCrtDt());
                dto.setExcnEndDt(excn.getExcnEndDt());
            }
        }
        dto.setExcnList(excnDtos);
        return dto;
    }

    public static EntityChnDetectMast toEntity(DtoChnDetectMast dto) {
        return EntityChnDetectMast.builder()
                .chnDtctMstId(dto.getChnDtctMstId())
                .cprsYr(dto.getCprsYr())
                .crtrYr(dto.getCrtrYr())
                .chnDtctSno(dto.getChnDtctSno())
                .chnDtctId(dto.getChnDtctId())
                .chnDtctCnt(dto.getChnDtctCnt())
                .rlbDtctCnt(dto.getRlbDtctCnt())
                .pnuMpngCnt(dto.getPnuMpngCnt())
                .lrmSyncYmd(dto.getLrmSyncYmd())
                .pathNm(dto.getPathNm())
                .isNationwide(dto.getIsNationwide() != null ? dto.getIsNationwide() : false)
                .prevChnDtctId(dto.getPrevChnDtctId())
                .failures(dto.getFailures())
                .rmk(dto.getRmk())
                .crtDt(dto.getCrtDt())
                .crtEpno(dto.getCrtEpno())
                .crtIp(dto.getCrtIp())
                .chgDt(dto.getChgDt())
                .chgEpno(dto.getChgEpno())
                .chgIp(dto.getChgIp())
                .delYn(dto.getDelYn())
                .reqEpno(dto.getReqEpno())
                .reqIp(dto.getReqIp())
                .build();
    }

}
