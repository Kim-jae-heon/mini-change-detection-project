package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityRlbChnDetectTotal {
    private String statsSrno;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String chnDtctMstId;
    private String chnCd;
    private String bfClsCd;
    private String afClsCd;
    private String chnDtctCnt;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;
}
