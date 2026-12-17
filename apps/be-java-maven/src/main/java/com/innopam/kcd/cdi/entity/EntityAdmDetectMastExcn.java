package com.innopam.kcd.cdi.entity;

import com.innopam.kcd.cdi.config.ChnDetectExcnStep;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityAdmDetectMastExcn {
    private String srno;
    private String admDtctMstId; // Changed from chnDtctMstId
    private String excnStepCd;
    private String excnStep;
    private String excnPgrt;
    private String excnEndDt;
    private String errCd;
    private String errMsg;
    private String crtDt;

    public void setStep(ChnDetectExcnStep excnStep) {
        this.excnStepCd = Integer.toString(excnStep.getCode());
        this.excnStep = excnStep.getId();
        this.excnPgrt = Integer.toString(excnStep.getPgrt());
    }
}
