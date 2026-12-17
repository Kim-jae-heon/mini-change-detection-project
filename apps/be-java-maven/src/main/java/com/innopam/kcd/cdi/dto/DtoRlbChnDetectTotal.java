package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityRlbChnDetectTotal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoRlbChnDetectTotal {

    private String statsSrno;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String chnDtctMstId;
    private String chnCd;
    private String bfClsCd;
    private String afClsCd;
    private String chnDtctCnt;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;

    public static DtoRlbChnDetectTotal fromEntity(EntityRlbChnDetectTotal entity) {
        return DtoRlbChnDetectTotal.builder()
                .statsSrno(entity.getStatsSrno())
                .cprsYr(entity.getCprsYr())
                .crtrYr(entity.getCrtrYr())
                .chnDtctSno(entity.getChnDtctSno())
                .chnDtctId(entity.getChnDtctId())
                .chnDtctMstId(entity.getChnDtctMstId())
                .chnCd(entity.getChnCd())
                .bfClsCd(entity.getBfClsCd())
                .afClsCd(entity.getAfClsCd())
                .chnDtctCnt(entity.getChnDtctCnt())
                .rmk(entity.getRmk())
                .crtDt(entity.getCrtDt())
                .crtEpno(entity.getCrtEpno())
                .crtIp(entity.getCrtIp())
                .chgDt(entity.getChgDt())
                .chgEpno(entity.getChgEpno())
                .chgIp(entity.getChgIp())
                .delYn(entity.getDelYn())
                .build();
    }

    public static EntityRlbChnDetectTotal toEntity(DtoRlbChnDetectTotal dto) {
        return EntityRlbChnDetectTotal.builder()
                .statsSrno(dto.getStatsSrno())
                .cprsYr(dto.getCprsYr())
                .crtrYr(dto.getCrtrYr())
                .chnDtctSno(dto.getChnDtctSno())
                .chnDtctId(dto.getChnDtctId())
                .chnDtctMstId(dto.getChnDtctMstId())
                .chnCd(dto.getChnCd())
                .bfClsCd(dto.getBfClsCd())
                .afClsCd(dto.getAfClsCd())
                .chnDtctCnt(dto.getChnDtctCnt())
                .rmk(dto.getRmk())
                .crtDt(dto.getCrtDt())
                .crtEpno(dto.getCrtEpno())
                .crtIp(dto.getCrtIp())
                .chgDt(dto.getChgDt())
                .chgEpno(dto.getChgEpno())
                .chgIp(dto.getChgIp())
                .delYn(dto.getDelYn())
                .build();
    }

}
