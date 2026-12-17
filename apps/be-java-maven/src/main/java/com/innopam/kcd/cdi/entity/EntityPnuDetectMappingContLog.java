package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityPnuDetectMappingContLog {
    private String srno;
    private String chnDtctMstId;
    private String chnDtctContId;
    private String cprsYr;
    private String crtrYr;
    private String chnDtctSno;
    private String chnDtctId;
    private String mpqdNo;
    private String errCd;
    private String errMsg;
    private String crtDt;
}
