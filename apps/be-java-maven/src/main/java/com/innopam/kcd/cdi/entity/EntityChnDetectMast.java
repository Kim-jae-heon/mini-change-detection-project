package com.innopam.kcd.cdi.entity;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityChnDetectMast {
    private String chnDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String chnDtctCnt;
    private String rlbDtctCnt;
    private String pnuMpngCnt;
    private String lrmSyncYmd;
    private String pathNm;
    List< EntityChnDetectMastExcn> excnList;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;
    private Boolean isNationwide;
    private String prevChnDtctId;
    private List<String> failures;
    //
    private String reqEpno;
    private String reqIp;
}
