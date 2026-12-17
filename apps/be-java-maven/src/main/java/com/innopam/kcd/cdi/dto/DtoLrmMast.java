package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityLrmMast;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoLrmMast {
    private String lrmSyncYmd;
    private String cnt;
    private String totalCnt;
    private String syncedCnt;
    private String estEndDt;
    private String syncStatus;
    private String crtDt;
    private String delYn;

    public static DtoLrmMast fromEntity(EntityLrmMast entity) {
        return DtoLrmMast.builder()
                .lrmSyncYmd(entity.getLrmSyncYmd())
                .cnt(entity.getCnt())
                .totalCnt(entity.getTotalCnt())
                .syncedCnt(entity.getSyncedCnt())
                .estEndDt(entity.getEstEndDt())
                .syncStatus(entity.getSyncStatus())
                .crtDt(entity.getCrtDt())
                .delYn(entity.getDelYn())
                .build();
    }

    public static EntityLrmMast toEntity(DtoLrmMast dto) {
        return EntityLrmMast.builder()
                .lrmSyncYmd(dto.getLrmSyncYmd())
                .cnt(dto.getCnt())
                .totalCnt(dto.getTotalCnt())
                .syncedCnt(dto.getSyncedCnt())
                .estEndDt(dto.getEstEndDt())
                .syncStatus(dto.getSyncStatus())
                .crtDt(dto.getCrtDt())
                .delYn(dto.getDelYn())
                .build();
    }

}
