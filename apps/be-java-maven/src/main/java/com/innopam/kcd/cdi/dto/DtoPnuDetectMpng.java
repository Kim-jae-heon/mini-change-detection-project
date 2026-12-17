package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityPnuDetectMpng;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoPnuDetectMpng {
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

    public static DtoPnuDetectMpng fromEntity(EntityPnuDetectMpng entity) {
        return DtoPnuDetectMpng.builder()
                .pnuMpngId(entity.getPnuMpngId())
                .lrmSyncYmd(entity.getLrmSyncYmd())
                .pnu(entity.getPnu())
                .pnuSqms(entity.getPnuSqms())
                .pnuDtctSqms(entity.getPnuDtctSqms())
                .chnDtctSqms(entity.getChnDtctSqms())
                .chnDtctMstId(entity.getChnDtctMstId())
                .chnDtctContId(entity.getChnDtctContId())
                .chnDtctId(entity.getChnDtctId())
                .chnDtctObjtId(entity.getChnDtctObjtId())
                .crtDt(entity.getCrtDt())
                .build();
    }

    public static EntityPnuDetectMpng toEntity(DtoPnuDetectMpng dto) {
        return EntityPnuDetectMpng.builder()
                .pnuMpngId(dto.getPnuMpngId())
                .lrmSyncYmd(dto.getLrmSyncYmd())
                .pnu(dto.getPnu())
                .pnuSqms(dto.getPnuSqms())
                .pnuDtctSqms(dto.getPnuDtctSqms())
                .chnDtctSqms(dto.getChnDtctSqms())
                .chnDtctMstId(dto.getChnDtctMstId())
                .chnDtctContId(dto.getChnDtctContId())
                .chnDtctId(dto.getChnDtctId())
                .chnDtctObjtId(dto.getChnDtctObjtId())
                .crtDt(dto.getCrtDt())
                .build();
    }

}
