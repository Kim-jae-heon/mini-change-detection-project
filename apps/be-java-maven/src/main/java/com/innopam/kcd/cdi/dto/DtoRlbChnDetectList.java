package com.innopam.kcd.cdi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectList;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoRlbChnDetectList {

    private String pnuChnDtctId;
    private String ldgnoChnDtctId;
    private String pnuDtctId;
    private String pnu;
    private String ldgno;
    private String lrmSyncYmd;
    private String pnuSyncYmd;
    private String mpqdNo;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String chnDtctMstId;
    private String chnDtctObjtId;
    private String chnDtctContId;
    private String chnCd;
    private String chnDtctProb;
    private String bfClsCd;
    private String bfClsProb;
    private String afClsCd;
    private String afClsProb;
    private String pnuSqms;
    private String pnuDtctSqms;
    private String chnDtctSqms;
    private String stbltYn;
    private String incyCd;
    private String incyRsnCont;
    private String lockYn;
    private String lblYn;
    private String chgYn;
    private String rsatctNo;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;
    
    @JsonProperty("geom")
    @JsonRawValue
    private String geom;

    public static DtoRlbChnDetectList fromEntity(EntityRlbChnDetectList entity) {
        return DtoRlbChnDetectList.builder()
                .pnuChnDtctId(entity.getPnu() + "_" + entity.getChnDtctId())
                .ldgnoChnDtctId(entity.getLdgno() != null ? entity.getLdgno() + "_" + entity.getChnDtctId() : null)
                .pnuDtctId(entity.getPnuDtctId())
                .pnu(entity.getPnu())
                .ldgno(entity.getLdgno())
                .lrmSyncYmd(entity.getLrmSyncYmd())
                .pnuSyncYmd(entity.getPnuSyncYmd())
                .mpqdNo(entity.getMpqdNo())
                .cprsYr(entity.getCprsYr())
                .crtrYr(entity.getCrtrYr())
                .chnDtctSno(entity.getChnDtctSno())
                .chnDtctId(entity.getChnDtctId())
                .chnDtctMstId(entity.getChnDtctMstId())
                .chnDtctObjtId(entity.getChnDtctObjtId())
                .chnDtctContId(entity.getChnDtctContId())
                .chnCd(entity.getChnCd())
                .chnDtctProb(entity.getChnDtctProb())
                .bfClsCd(entity.getBfClsCd())
                .bfClsProb(entity.getBfClsProb())
                .afClsCd(entity.getAfClsCd())
                .afClsProb(entity.getAfClsProb())
                .pnuSqms(entity.getPnuSqms())
                .pnuDtctSqms(entity.getPnuDtctSqms())
                .chnDtctSqms(entity.getChnDtctSqms())
                .stbltYn(entity.getStbltYn())
                .incyCd(entity.getIncyCd())
                .incyRsnCont(entity.getIncyRsnCont())
                .lockYn(entity.getLockYn())
                .lblYn(entity.getLblYn())
                .chgYn(entity.getChgYn())
                .rsatctNo(entity.getRsatctNo())
                .rmk(entity.getRmk())
                .crtDt(entity.getCrtDt())
                .crtEpno(entity.getCrtEpno())
                .crtIp(entity.getCrtIp())
                .chgDt(entity.getChgDt())
                .chgEpno(entity.getChgEpno())
                .chgIp(entity.getChgIp())
                .delYn(entity.getDelYn())
                .geom(entity.getGeom())
                .build();
    }

    public static EntityRlbChnDetectList toEntity(DtoRlbChnDetectList dto) {
        return EntityRlbChnDetectList.builder()
                .pnuDtctId(dto.getPnuDtctId())
                .lrmSyncYmd(dto.getLrmSyncYmd())
                .pnu(dto.getPnu())
                .ldgno(dto.getLdgno())
                .pnuSyncYmd(dto.getPnuSyncYmd())
                .mpqdNo(dto.getMpqdNo())
                .cprsYr(dto.getCprsYr())
                .crtrYr(dto.getCrtrYr())
                .chnDtctSno(dto.getChnDtctSno())
                .chnDtctId(dto.getChnDtctId())
                .chnDtctMstId(dto.getChnDtctMstId())
                .chnDtctObjtId(dto.getChnDtctObjtId())
                .chnDtctContId(dto.getChnDtctContId())
                .chnCd(dto.getChnCd())
                .chnDtctProb(dto.getChnDtctProb())
                .bfClsCd(dto.getBfClsCd())
                .bfClsProb(dto.getBfClsProb())
                .afClsCd(dto.getAfClsCd())
                .afClsProb(dto.getAfClsProb())
                .pnuSqms(dto.getPnuSqms())
                .pnuDtctSqms(dto.getPnuDtctSqms())
                .chnDtctSqms(dto.getChnDtctSqms())
                .stbltYn(dto.getStbltYn())
                .incyCd(dto.getIncyCd())
                .incyRsnCont(dto.getIncyRsnCont())
                .lockYn(dto.getLockYn())
                .lblYn(dto.getLblYn())
                .chgYn(dto.getChgYn())
                .rsatctNo(dto.getRsatctNo())
                .rmk(dto.getRmk())
                .crtDt(dto.getCrtDt())
                .crtEpno(dto.getCrtEpno())
                .crtIp(dto.getCrtIp())
                .chgDt(dto.getChgDt())
                .chgEpno(dto.getChgEpno())
                .chgIp(dto.getChgIp())
                .delYn(dto.getDelYn())
                .geom(dto.getGeom())
                .build();
    }

}
