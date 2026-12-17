package com.innopam.kcd.cdi.dto;

import org.locationtech.jts.geom.Geometry;

import com.innopam.kcd.cdi.entity.EntityLrmCont;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoLrmCont {
    private String srno;
    private String lrmSyncYmd;
    private String gid;
    private String pnu;
    private String jibun;
    private String insertDt;
    private String shapeText;
    private Geometry shape;

    public static DtoLrmCont fromEntity(EntityLrmCont entity) {
        return DtoLrmCont.builder()
                .srno(entity.getSrno())
                .lrmSyncYmd(entity.getLrmSyncYmd())
                .gid(entity.getGid())
                .pnu(entity.getPnu())
                .jibun(entity.getJibun())
                .insertDt(entity.getInsertDt())
                .shapeText(entity.getShapeText())
                .shape(entity.getShape())
                .build();
    }

    public static EntityLrmCont toEntity(DtoLrmCont dto) {
        return EntityLrmCont.builder()
                .srno(dto.getSrno())
                .lrmSyncYmd(dto.getLrmSyncYmd())
                .gid(dto.getGid())
                .pnu(dto.getPnu())
                .jibun(dto.getJibun())
                .insertDt(dto.getInsertDt())
                .shapeText(dto.getShapeText())
                .shape(dto.getShape())
                .build();
    }

}
