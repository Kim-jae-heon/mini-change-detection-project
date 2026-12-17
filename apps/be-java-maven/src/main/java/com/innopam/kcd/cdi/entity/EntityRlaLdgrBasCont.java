package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityRlaLdgrBasCont {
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
    private String mpqdNo;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;
}
