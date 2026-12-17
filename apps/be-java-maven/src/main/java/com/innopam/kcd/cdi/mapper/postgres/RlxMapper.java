package com.innopam.kcd.cdi.mapper.postgres;

import java.util.List;
import java.util.Map;

import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasCont;
import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasMast;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectList;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectTotal;

public interface RlxMapper {

    // ====================================================================================================
    // ====================================================================================================

    String                          rlaLdgrBasMastLatestSyncYmd();
    int                             rlaLdgrBasMastUpsert(EntityRlaLdgrBasMast entity);
    int                             rlaLdgrBasMastRemove(String pnuSyncYmd);

    // ====================================================================================================

    int                             rlaLdgrBasContInsert(EntityRlaLdgrBasCont entity);
    int                             rlaLdgrBasContInsertList(List<EntityRlaLdgrBasCont> list);

    int                             rlaLdgrBasContRemove(String pnuSyncYmd);
    int                             rlaLdgrBasContFillMpqdNoFromShape(Map<String, Object> params);
    int                             rlaLdgrBasContAnalyze();

    // ====================================================================================================

    int                             rlbChnDetectListBuild(Map<String, Object> params);
    int                             rlbChnDetectListBuildExcludedArea(Map<String, Object> params);
    int                             rlbChnDetectListBuildFails(Map<String, Object> params);
    List<String>                    selectRecoverChnCd3PnuList(String chnDtctMstId);

    List<EntityRlbChnDetectList>    rlbChnDetectListSelect(Map<String, Object> params);
    int                             rlbChnDetectListRemove(String pnuSyncYmd, String chnDtctMstId);
    int                             rlbChnDetectListSyncUpsertWithPoint(EntityRlbChnDetectList entity);
    int                             rlbChnDetectListUpdateStblt(EntityRlbChnDetectList entity);
    List<Map<String, Object>>       selectChnDtctMpqdListForShp(Map<String, Object> params);
    List<EntityRlbChnDetectList>    selectChnDtctContPartitionByMpqdForShp(Map<String, Object> params);
    int                             rlbChnDetectListRemoveByChnDtctMstId(String chnDtctMstId);
    List<EntityRlbChnDetectList>    selectChnDtctContForShp(Map<String, Object> params);

    Integer                         rlbChnDetectListSridSelect(Map<String, Object> params);
    int                             rlbChnDetectListUpdatePrevToCurrent(Map<String, Object> params);
    int                             updateRlbChnDetectListLblYn(Map<String, Object> params);

    // ====================================================================================================

    int                             rlbChnDetectTotalBuild(String chnDtctMstId, String reqEpno, String reqIp);
    List<EntityRlbChnDetectTotal>   rlbChnDetectTotalSelect(Map<String, Object> params);
    int                             rlbChnDetectTotalRemove(String chnDtctMstId);

    // ====================================================================================================
    // ====================================================================================================

    int                             ntnwMpqdSyncFromLdgr();

}
