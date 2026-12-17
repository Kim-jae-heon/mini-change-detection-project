package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasMast;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoRlaLdgrBasMast {
    private String pnuSyncYmd;
    private String cnt;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;

    public static DtoRlaLdgrBasMast fromEntity(EntityRlaLdgrBasMast entity) {
        return DtoRlaLdgrBasMast.builder()
            .pnuSyncYmd(entity.getPnuSyncYmd())
            .cnt(entity.getCnt())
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

    public static EntityRlaLdgrBasMast toEntity(DtoRlaLdgrBasMast dto) {
        return EntityRlaLdgrBasMast.builder()
            .pnuSyncYmd(dto.getPnuSyncYmd())
            .cnt(dto.getCnt())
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
