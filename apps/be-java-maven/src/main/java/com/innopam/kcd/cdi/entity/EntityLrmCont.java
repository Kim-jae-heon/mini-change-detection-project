package com.innopam.kcd.cdi.entity;

import org.locationtech.jts.geom.Geometry;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityLrmCont {
    private String srno;
    private String lrmSyncYmd;
    private String gid;
    private String pnu;
    private String jibun;
    private String insertDt;
    private String shapeText;
    private String geometry;
    private Geometry shape;
}
