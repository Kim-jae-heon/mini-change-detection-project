package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityChnDetectMastFile {
    private String srno;
    private String chnDtctMstId;
    private String rsltPthNm;
    private String rsltExt;
    private String rsltCnt;
    private String errCd;
    private String errMsg;
    private String crtDt;
}
