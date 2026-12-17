package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityPnuDetectMpng {
    private String pnuMpngId;
    private String lrmSyncYmd;
    private String pnu;
    private String pnuSqms;
    private String pnuDtctSqms;
    private String chnDtctSqms;
    private String chnDtctMstId;
    private String chnDtctContId;
    private String chnDtctId;
    private String chnDtctObjtId;
    private String crtDt;
}
