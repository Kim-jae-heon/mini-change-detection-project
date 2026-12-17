package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityChnDetectUploadLog {
    private String srno;
    private String chnDtctMstId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String upldDt;
    private String upldStat;
    private String upldPgrt;
    private String upldBgngDt;
    private String upldEndDt;
    private String errCd;
    private String errMsg;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
}
