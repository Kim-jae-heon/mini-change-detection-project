package com.innopam.kcd.cdi.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.innopam.kcd.cdi.entity.EntityLrmCont;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoLrmPnu {
    private String pnu;
    private String jibun;
    @JsonRawValue
    private String geometry;

    public static DtoLrmPnu fromEntity(EntityLrmCont entity) {
        return DtoLrmPnu.builder()
                .pnu(entity.getPnu())
                .jibun(entity.getJibun())
                .geometry(entity.getGeometry())
                .build();
    }

}
