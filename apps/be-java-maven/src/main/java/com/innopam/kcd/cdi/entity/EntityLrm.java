package com.innopam.kcd.cdi.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityLrm {
    private String gid;
    private String pnu;
    private String jibun;
    private String insertDt;
    private String shape;
}
