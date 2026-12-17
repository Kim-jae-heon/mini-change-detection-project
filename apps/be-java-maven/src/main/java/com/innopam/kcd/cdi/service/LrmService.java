package com.innopam.kcd.cdi.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.innopam.kcd.cdi.dto.DtoLrmMast;
import com.innopam.kcd.cdi.entity.EntityLrmCont;
import com.innopam.kcd.cdi.entity.EntityLrmMast;

@Service
public interface LrmService {

    // ====================================================================================================

    List<EntityLrmMast> lrmMastSelect(Map<String, Object> params);
    EntityLrmMast       lrmMastGet(String lrmSyncYmd);
    EntityLrmMast       lrmMastUpsert(DtoLrmMast dtoRequest);

    // ====================================================================================================

    // ====================================================================================================

    void                lrmContSyncFromAsync(String lrmSyncYmd);
    int                 lrmContSyncFrom(String lrmSyncYmd);

    // ====================================================================================================

    List<EntityLrmCont> ngnpLrmContSelect(Map<String, Object> params);

    List<EntityLrmCont> ngnpLrmContSelect(String pnu);
    EntityLrmCont       ngnpLrmContGet(String pnu);
    // int                 ngnpLrmContRemove();

    // ====================================================================================================

    EntityLrmCont       lrmPnuSelectByCoordinate(double lon, double lat);

    // ====================================================================================================

}
