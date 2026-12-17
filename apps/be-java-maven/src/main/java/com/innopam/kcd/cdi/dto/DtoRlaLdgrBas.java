package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasCont;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoRlaLdgrBas {
    private String pnuSyncYmd;
    private String ldgno;
    private String stntCd;
    private String ltnoNo;
    private String pnu;
    private String ldgrSqms;
    private String rdadr;
    private String rdblno;
    private String dtlRdadr;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String mpqdNo;
    private String delYn;

    public static DtoRlaLdgrBas fromEntity(EntityRlaLdgrBasCont entity) {
        return DtoRlaLdgrBas.builder()
            .pnuSyncYmd(entity.getPnuSyncYmd())
            .ldgno(entity.getLdgno())
            .stntCd(entity.getStntCd())
            .ltnoNo(entity.getLtnoNo())
            .pnu(entity.getPnu())
            .ldgrSqms(entity.getLdgrSqms())
            .rdadr(entity.getRdadr())
            .rdblno(entity.getRdblno())
            .dtlRdadr(entity.getDtlRdadr())
            .rmk(entity.getRmk())
            .crtDt(entity.getCrtDt())
            .crtEpno(entity.getCrtEpno())
            .crtIp(entity.getCrtIp())
            .chgDt(entity.getChgDt())
            .chgEpno(entity.getChgEpno())
            .chgIp(entity.getChgIp())
            .mpqdNo(entity.getMpqdNo())
            .delYn(entity.getDelYn())
            .build();
    }

    public static EntityRlaLdgrBasCont toEntity(DtoRlaLdgrBas dto) {
        return EntityRlaLdgrBasCont.builder()
            .pnuSyncYmd(dto.getPnuSyncYmd())
            .ldgno(dto.getLdgno())
            .stntCd(dto.getStntCd())
            .ltnoNo(dto.getLtnoNo())
            .pnu(dto.getPnu())
            .ldgrSqms(dto.getLdgrSqms())
            .rdadr(dto.getRdadr())
            .rdblno(dto.getRdblno())
            .dtlRdadr(dto.getDtlRdadr())
            .rmk(dto.getRmk())
            .crtDt(dto.getCrtDt())
            .crtEpno(dto.getCrtEpno())
            .crtIp(dto.getCrtIp())
            .chgDt(dto.getChgDt())
            .chgEpno(dto.getChgEpno())
            .chgIp(dto.getChgIp())
            .mpqdNo(dto.getMpqdNo())
            .delYn(dto.getDelYn())
            .build();
    }

}
