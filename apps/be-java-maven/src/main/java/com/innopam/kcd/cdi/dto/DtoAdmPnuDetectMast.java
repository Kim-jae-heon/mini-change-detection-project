package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityAdmPnuDetectMast;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoAdmPnuDetectMast {
    private String admDtctMstId;
    private String xlsxPthNm;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;

    public static DtoAdmPnuDetectMast fromEntity(EntityAdmPnuDetectMast entity) {
        DtoAdmPnuDetectMast dto = DtoAdmPnuDetectMast.builder()
                .admDtctMstId(entity.getAdmDtctMstId())
                .xlsxPthNm(entity.getXlsxPthNm())
                .rmk(entity.getRmk())
                .crtDt(entity.getCrtDt())
                .crtEpno(entity.getCrtEpno())
                .crtIp(entity.getCrtIp())
                .chgDt(entity.getChgDt())
                .chgEpno(entity.getChgEpno())
                .chgIp(entity.getChgIp())
                .delYn(entity.getDelYn())
                .build();
        return dto;
    }

    public static EntityAdmPnuDetectMast toEntity(DtoAdmPnuDetectMast dto) {
        EntityAdmPnuDetectMast entity = new EntityAdmPnuDetectMast();
        entity.setAdmDtctMstId(dto.getAdmDtctMstId());
        entity.setXlsxPthNm(dto.getXlsxPthNm());
        entity.setRmk(dto.getRmk());
        entity.setCrtDt(dto.getCrtDt());
        entity.setCrtEpno(dto.getCrtEpno());
        entity.setCrtIp(dto.getCrtIp());
        entity.setChgDt(dto.getChgDt());
        entity.setChgEpno(dto.getChgEpno());
        entity.setChgIp(dto.getChgIp());
        entity.setDelYn(dto.getDelYn());
        return entity;
    }

}
