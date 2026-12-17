package com.innopam.kcd.cdi.mapper.postgres;

import java.util.List;
import java.util.Map;

import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.entity.EntityPnuDetectMpng;

public interface PnuMapper {

    // ====================================================================================================
    // ====================================================================================================

    int                         pnuDetectMpngPartitionCreate(String chnDtctMstId);
    int                         pnuDetectMpngPartitionRemove(String chnDtctMstId);

    // ====================================================================================================

    int                         pnuDetectMpngBuild(EntityChnDetectMast entity);

    List<EntityPnuDetectMpng>   pnuDetectMpngSelect(Map<String, Object> params);
    int                         pnuDetectMpngRemove(String chnDtctMstId);

    // ====================================================================================================
    // ====================================================================================================

}
