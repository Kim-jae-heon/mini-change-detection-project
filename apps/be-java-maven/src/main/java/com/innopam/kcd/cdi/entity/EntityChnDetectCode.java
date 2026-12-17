package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityChnDetectCode {
    private String srno;
    private String code;
    private String codeId;
    private String codeNm;
    private String codeEn;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
}
