package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityChnDetectCode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoChnDetectCode {
    private String srno;
    private String code;
    private String codeId;
    private String codeNm;
    private String codeEn;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;

    public static DtoChnDetectCode fromEntity(EntityChnDetectCode entity) {
        return DtoChnDetectCode.builder()
                .srno(entity.getSrno())
                .code(entity.getCode())
                .codeId(entity.getCodeId())
                .codeNm(entity.getCodeNm())
                .codeEn(entity.getCodeEn())
                .rmk(entity.getRmk())
                .crtDt(entity.getCrtDt())
                .crtEpno(entity.getCrtEpno())
                .crtIp(entity.getCrtIp())
                .build();
    }

    public static EntityChnDetectCode toEntity(DtoChnDetectCode dto) {
        return EntityChnDetectCode.builder()
                .srno(dto.getSrno())
                .code(dto.getCode())
                .codeId(dto.getCodeId())
                .codeNm(dto.getCodeNm())
                .codeEn(dto.getCodeEn())
                .rmk(dto.getRmk())
                .crtDt(dto.getCrtDt())
                .crtEpno(dto.getCrtEpno())
                .crtIp(dto.getCrtIp())
                .build();
    }
}
