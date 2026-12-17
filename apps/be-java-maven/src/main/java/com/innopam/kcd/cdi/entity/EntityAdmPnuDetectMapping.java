package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityAdmPnuDetectMapping {
    private String admPnuDtctId;
    private String admDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctMstId;
    private String chnDtctContId;
    private String mpqdNo;
    private String chnDtctId;
    private String chnDtctObjtId;
    private String lrmSyncYmd;
    private String pnu;
    private String pnuSqms;
    private String pnuDtctSqms;
    private String chnDtctSqms;
    private String chnCd;
    private String chnDtctProb;
    private String bfClsCd;
    private String bfClsProb;
    private String afClsCd;
    private String afClsProb;
    private String crtDt;
}
