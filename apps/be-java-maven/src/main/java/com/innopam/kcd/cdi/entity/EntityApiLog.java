package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityApiLog {
    private String srno;
    private String apiId;
    private String apiPth;
    private String apiParm;
    private String errCd;
    private String errMsg;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
}
