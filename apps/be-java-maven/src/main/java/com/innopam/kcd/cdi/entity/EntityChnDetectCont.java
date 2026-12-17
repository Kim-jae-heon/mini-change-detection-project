package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityChnDetectCont {
    private String chnDtctContId;
    private String chnDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String mpqdNo;
    private String chnDtctId;
    private String chnDtctObjtId;
    private String chnDtctPolygon;
    private String chnDtctSqms;
    private String chnCd;
    private String chnDtctJson;
    private String chnDtctProb;
    private String bfClsCd;
    private String bfClsProb;
    private String afClsCd;
    private String afClsProb;
    private String pnus;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String delYn;
    //
    private String reqEpno;
    private String reqIp;
}
