package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityLrmMast {
    private String lrmSyncYmd;
    private String cnt;
    private String totalCnt;
    private String syncedCnt;
    private String estEndDt;
    private String syncStatus;
    private String crtDt;
    private String delYn;
}
