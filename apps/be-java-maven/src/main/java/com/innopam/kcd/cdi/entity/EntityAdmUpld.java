package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityAdmUpld {
    private String admDtctMstId;
    private String pnu;
    private String addr;
    private String crtDt;
}
