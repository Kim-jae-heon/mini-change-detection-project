package com.innopam.kcd.cdi.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.innopam.kcd.cdi.config.ChnDetectExcnStep;
import com.innopam.kcd.cdi.entity.EntityChnDetectCont;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;

@Service
public interface ChnService {

    List<EntityChnDetectMast>   chnDetectMastSelect(String chnDtctMstId);
    List<EntityChnDetectMast>   chnDetectMastSelect(String chnDtctMstId, String cprsYr, String crtrYr, String chnDtctSno);
    EntityChnDetectMast         chnDetectMastGet(String chnDtctMstId);
    EntityChnDetectMast         chnDetectMastGet(String cprsYr, String crtrYr, String chnDtctSno);
    EntityChnDetectMast         chnDetectMastRegist(EntityChnDetectMast entityRequest);
    boolean                     chnDetectMastRemove(String chnDtctMstId);
    int                         chnDetectMastExcnInsert(String chnDtctMstId, ChnDetectExcnStep excnStep);
    int                         chnDetectMastExcnInsertError(String chnDtctMstId, String errCd, String errMsg);
    EntityChnDetectMast         chnDetectMastActionExcnStep(String chnDtctMstId, String excnStepCd, String reqEpno, String reqIp);
    EntityChnDetectMast         chnDetectMastActionExcnStep(String chnDtctMstId, ChnDetectExcnStep excnStep, String reqEpno, String reqIp);
    void                        chnDetectMastExcnStepAll(String chnDtctMstId, String chnDtctId, String reqEpno, String reqIp);
    void                        insertKamcoCdsTbPnu(String chnDtctId);
    List<EntityChnDetectCont>   chnDetectContSelect(String chnDtctMstId, Integer pageIndex, Integer pageSize);
    List<EntityChnDetectCont>   chnDetectContSelectByPnu(String chnDtctMstId, String pnu);
    List<EntityChnDetectCont>   chnDetectContSelectByUuidIncludePnu(String chnDtctId, String chnDtctObjtId, Integer pageIndex, Integer pageSize);

}
