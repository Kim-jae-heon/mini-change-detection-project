package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityNtnwMpqd {
    private String id;
    private String geom;
    private String fid;
    private String mpqdNo;
    private String mpqdNm;
    //
    private String reqEpno;
    private String reqIp;
}
