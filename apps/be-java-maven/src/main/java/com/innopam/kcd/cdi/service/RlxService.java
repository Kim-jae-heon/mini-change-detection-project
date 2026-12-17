package com.innopam.kcd.cdi.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.innopam.kcd.cdi.entity.EntityRlbChnDetectList;

@Service
public interface RlxService {

    // ====================================================================================================
    // ====================================================================================================

    int                             chnRlaLdgrBasSyncFrom();
    int                             rlaLdgrBasContFillMpqdNoFromShape(String pnuSyncYmd, int batchSize);

    // ====================================================================================================

    boolean                         chnRlbShpFileCopyToGeoserver(String chnDtctId, String reqEpno, String reqIp);
    boolean                         chnRlbShpFileCopyToGeoserverFromKamco(String chnDtctId, String reqEpno, String reqIp);

    int                             chnRlbChnDetectListBuild(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);

    List<EntityRlbChnDetectList>    chnRlbChnDetectListfromPg(String chnDtctId, String yyyymmdd, String reqEpno, String reqIp);
    EntityRlbChnDetectList          chnRlbChnDetectListFromPgByObjtId(String chnDtctObjtId, String reqEpno, String reqIp);
    EntityRlbChnDetectList          updateRlbChnDetectListLblYn(String chnDtctObjtId, String lblYn, String reqEpno, String reqIp);
    
    int                             chnRlbChnDetectListSyncNoChange(String yyyymmdd);
    List<EntityRlbChnDetectList>    getRlbChnDetectListNoChangeByChnDtctId(String chnDtctId, String yyyymmdd, String reqEpno, String reqIp);
    EntityRlbChnDetectList          updateRlbChnDetectNoChangeLblYn(String pnu_chnDtctId, String lblYn, String reqEpno, String reqIp);
    EntityRlbChnDetectList          updateRlbChnDetectNoChangeLblYnByLdgno(String ldgno_chnDtctId, String lblYn, String reqEpno, String reqIp);

    int                             chnRlbChnDetectListSyncInto(String pnuSyncYmd, String chnDtctMstId);


    int                             chnRlbChnDetectListBuildNoChangeInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);
    int                             chnRlbChnDetectListBuildExcludedAreaInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);
    int                             chnRlbChnDetectListBuildFailsInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);
    int                             chnRlbChnDetectListBuildExcludedAreaInPg(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);
    int                             chnRlbChnDetectListBuildFailsInPg(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);
    int                             recoverChnCd3InOracleByPg(String chnDtctMstId, String pnuMstId, int batchSize);
    int                             chnRlbChnDetectListUpdatePrevToCurrentInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);
    int                             chnRlbChnDetectListUpdatePrevToCurrentInPg(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp);

    // ====================================================================================================

    int                             chnRlbChnDetectTotalBuild(String chnDtctMstId, String reqEpno, String reqIp);

    int                             chnRlbChnDetectTotalSyncInto(String chnDtctMstId);

    // ====================================================================================================
    // ====================================================================================================

    // ====================================================================================================
    // ====================================================================================================
}
