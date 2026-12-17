package com.innopam.kcd.cdi.mapper.postgres;

import java.util.List;
import java.util.Map;

import com.innopam.kcd.cdi.entity.EntityChnDetectCode;
import com.innopam.kcd.cdi.entity.EntityChnDetectCont;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.entity.EntityChnDetectMastExcn;
import com.innopam.kcd.cdi.entity.EntityChnDetectMastFile;

public interface ChnMapper {

    // ====================================================================================================
    // ====================================================================================================

    String                          getChnDtctMstId(String chnDtctId, String cprsYr, String crtrYr, String chnDtctSno);
    String                          getChnDtctId(String chnDtctMstId, String cprsYr, String crtrYr, String chnDtctSno);
    String                          getLatestActiveChnDtctId(Map<String, Object> params);
    List<EntityChnDetectMast>       chnDetectMastSelectLatest();
    List<EntityChnDetectMast>       chnDetectMastSelect(Map<String, Object> params);
    int                             chnDetectMastInsert(EntityChnDetectMast entity);

    int                             chnDetectMastUpdateChnDtctCnt(String chnDtctMstId);
    int                             chnDetectMastUpdateRlbDtctCnt(String chnDtctMstId);
    int                             chnDetectMastUpdatePnuMpngCnt(String chnDtctMstId);
    int                             chnDetectMastRemove(String chnDtctMstId);

    // ====================================================================================================
    // ====================================================================================================

    List<EntityChnDetectMastExcn>   chnDetectMastExcnSelect(Map<String, Object> params);
    int                             chnDetectMastExcnInsert(EntityChnDetectMastExcn entity);
    int                             chnDetectMastExcnInsertError(EntityChnDetectMastExcn entity);

    int                             chnDetectMastExcnRemove(String chnDtctMstId, String excnStepCd);

    // ====================================================================================================
    // ====================================================================================================

    int                             chnDetectContPartitionCreate(String chnDtctMstId);
    int                             chnDetectContPartitionRemove(String chnDtctMstId);

    // ====================================================================================================
    // ====================================================================================================

    int                             chnDetectMastFileInsert(EntityChnDetectMastFile entity);

    int                             chnDetectMastFileRemove(String chnDtctMstId, String srno);

    // ====================================================================================================
    // ====================================================================================================

    List<EntityChnDetectCont>       chnDetectContSelect(Map<String, Object> params);
    List<EntityChnDetectCont>       chnDetectContSelectByPnu(String chnDtctMstId, String pnu);
    int                             chnDetectContInsert(EntityChnDetectCont entity);
    int                             chnDetectContInsertList(List<EntityChnDetectCont> list);
    int                             chnDetectContRemove(String chnDtctMstId);

    // ====================================================================================================

    // ====================================================================================================

    List<EntityChnDetectCont>       chnDetectContSelectIncludePnu(Map<String, Object> params);

    // ====================================================================================================
    // ====================================================================================================

    List<EntityChnDetectCode>       chnDetectCodeSelect(Map<String, Object> params);

    // ====================================================================================================
    // ====================================================================================================

    int                             chnDetectMastMpqdListInsert(Map<String, Object> params);
    int                             chnDetectMastMpqdListRemove(String chnDtctMstId);
    List<String>                    getExcludedMpqdNos(String chnDtctMstId);
    List<String>                    getChnDetectMpqdList(String chnDtctMstId);
    int                             chnDetectMastFailsInsert(Map<String, Object> params);
    int                             chnDetectMastFailsRemove(String chnDtctMstId);
    List<String>                    getChnDetectFailsList(String chnDtctMstId);

}
