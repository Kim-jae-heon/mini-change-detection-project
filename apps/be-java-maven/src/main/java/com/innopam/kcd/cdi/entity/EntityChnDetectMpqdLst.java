package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityChnDetectMpqdLst {
    private String id;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String mpqdNo;
    private String chnDtctMstId;
    private String crtDt;
    // 
    private String reqEpno;
    private String reqIp;
}
