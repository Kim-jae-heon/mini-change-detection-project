package com.innopam.kcd.cdi.mapper.postgres;

import java.util.List;
import java.util.Map;

import com.innopam.kcd.cdi.entity.EntityLrmCont;
import com.innopam.kcd.cdi.entity.EntityLrmMast;

public interface LrmMapper {

    String              getLatestLrmYmd();

    List<EntityLrmMast> lrmMastSelect(Map<String, Object> params);
    int                 lrmMastUpsert(EntityLrmMast entity);
    int                 lrmMastUpdate(EntityLrmMast entity);

    int                 lrmContPartitionCreate(String lrmSyncYmd);
    List<EntityLrmCont> lrmContSelect(Map<String, Object> params);
    List<String>        lrmContSelectPnu(String lrmSyncYmd);

    int                 lrmContInsert(EntityLrmCont entity);
    int                 lrmContInsertList(List<EntityLrmCont> entityList);

    int                 lrmContRemove(String lrmSyncYmd, String pnu);

    EntityLrmCont       lrmPnuSelectByCoordinate(Map<String, Object> params);

}
