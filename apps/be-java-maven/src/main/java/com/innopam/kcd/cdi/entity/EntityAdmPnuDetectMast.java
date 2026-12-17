package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityAdmPnuDetectMast {
    private String admDtctMstId;
    private String xlsxPthNm;
    private String rmk;
    private String crtDt;
    private String crtEpno;
    private String crtIp;
    private String chgDt;
    private String chgEpno;
    private String chgIp;
    private String delYn;
    private String excnStep;
    private String excnPgrt;

    // Added for mapping parameter
    private String chnDtctMstId;
    private String cprsYr;
    private String crtrYr;

    // Pagination
    private Integer limit;
    private Integer offset;
}
