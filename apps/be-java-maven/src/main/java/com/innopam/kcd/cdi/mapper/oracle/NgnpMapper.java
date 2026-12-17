package com.innopam.kcd.cdi.mapper.oracle;

import java.util.List;
import java.util.Map;

import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasCont;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectList;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectTotal;

public interface NgnpMapper {

    List<EntityRlaLdgrBasCont>      rlaLdgrBasSelect(Map<String, Object> params);

    List<EntityRlbChnDetectList>    rlbChnDetectListSelect(Map<String, Object> params);
    List<EntityRlbChnDetectList>    rlbChnDetectListSyncSelect(Map<String, Object> params);

    int                             rlbChnDetectListInsert(EntityRlbChnDetectList entity);
    int                             rlbChnDetectListBuildNoChange(Map<String, Object> params);
    int                             rlbChnDetectListBuildExcludedArea(Map<String, Object> params);
    int                             rlbChnDetectListRecoverChnCd3ByPnuList(Map<String, Object> params);
    int                             rlbChnDetectListUpdatePrevToCurrent(Map<String, Object> params);
    int                             rlbChnDetectListUpdatePrevToCurrentNoMpqd(Map<String, Object> params);
    int                             updateRlbChnDetectListLblYn(Map<String, Object> params);

    List<EntityRlbChnDetectTotal>   rlbChnDetectTotalSelect(Map<String, Object> params);

    int                             rlbChnDetectTotalUpsert(EntityRlbChnDetectTotal entity);

    List<String>                    rlaTtlExmnTrgtMstPnuSelect();

}
