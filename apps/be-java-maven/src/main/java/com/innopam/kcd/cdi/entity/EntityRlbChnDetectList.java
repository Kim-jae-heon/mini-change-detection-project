package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityRlbChnDetectList {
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

    private String chnDtctPolygon;
    private String geom;
}
