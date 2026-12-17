package com.innopam.kcd.cdi.dto;

import com.innopam.kcd.cdi.entity.EntityChnDetectMastExcn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DtoChnDetectMastExcn {
    private String srno;
    private String chnDtctMstId;
    private String excnStepCd;
    private String excnStep;
    private String excnPgrt;
    private String excnEndDt;
    private String errCd;
    private String errMsg;
    private String crtDt;

    public static DtoChnDetectMastExcn fromEntity(EntityChnDetectMastExcn entity) {
        return DtoChnDetectMastExcn.builder()
                .srno(entity.getSrno())
                .chnDtctMstId(entity.getChnDtctMstId())
                .excnStepCd(entity.getExcnStepCd())
                .excnStep(entity.getExcnStep())
                .excnPgrt(entity.getExcnPgrt())
                .excnEndDt(entity.getExcnEndDt())
                .errCd(entity.getErrCd())
                .errMsg(entity.getErrMsg())
                .crtDt(entity.getCrtDt())
                .build();
    }

    public static EntityChnDetectMastExcn toEntity(DtoChnDetectMastExcn dto) {
        return EntityChnDetectMastExcn.builder()
                .srno(dto.getSrno())
                .chnDtctMstId(dto.getChnDtctMstId())
                .excnStepCd(dto.getExcnStepCd())
                .excnStep(dto.getExcnStep())
                .excnPgrt(dto.getExcnPgrt())
                .excnEndDt(dto.getExcnEndDt())
                .errCd(dto.getErrCd())
                .errMsg(dto.getErrMsg())
                .crtDt(dto.getCrtDt())
                .build();
    }

}
