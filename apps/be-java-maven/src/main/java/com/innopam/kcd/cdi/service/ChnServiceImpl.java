package com.innopam.kcd.cdi.service;

import java.time.LocalDateTime;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.geotools.api.data.FileDataStore;
import org.geotools.api.data.FileDataStoreFinder;
import org.geotools.api.data.SimpleFeatureSource;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.innopam.common.helper.FileHelper;
import com.innopam.kcd.cdi.config.CdiApiCode;
import com.innopam.kcd.cdi.config.ChnDetectConfig;
import com.innopam.kcd.cdi.config.ChnDetectExcnStep;
import com.innopam.kcd.cdi.entity.EntityChnDetectCode;
import com.innopam.kcd.cdi.entity.EntityChnDetectCont;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.entity.EntityChnDetectMastExcn;
import com.innopam.kcd.cdi.entity.EntityChnDetectMastFile;
import com.innopam.kcd.cdi.entity.EntityPnuDetectMpng;
import com.innopam.kcd.cdi.exception.CdiException;
import com.innopam.kcd.cdi.mapper.kamcocds.KamcoCdsMapper;
import com.innopam.kcd.cdi.mapper.postgres.ChnMapper;
import com.innopam.kcd.cdi.mapper.postgres.LrmMapper;
import com.innopam.kcd.cdi.mapper.postgres.PnuMapper;
import com.innopam.kcd.cdi.mapper.postgres.PostgresMapper;
import com.innopam.kcd.cdi.mapper.postgres.RlxMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class ChnServiceImpl implements ChnService {

    private static final String EXCN_STEP_CD_ERROR = "99";
    private static final String EXCN_STEP_ERROR = "error";
    private static final String EXCN_PGRT_ERROR = "-1";

    private final ChnDetectConfig chnDetectConfig;
    private final PostgresMapper postgresMapper;
    private final LrmMapper lrmMapper;
    private final ChnMapper chnMapper;
    private final PnuMapper pnuMapper;
    private final RlxMapper rlxMapper;
    private final RlxService rlxService;
    private final KamcoCdsMapper kamcoCdsMapper;

    private List<EntityChnDetectCode> chnDetectCdCache = null;
    private List<EntityChnDetectCode> chnDetectClsCdCache = null;

    // ====================================================================================================

    void chnDetectMastBuildExcnList(List<EntityChnDetectMast> entities) {
        for (EntityChnDetectMast entity : entities) {
            Map<String, Object> params = new HashMap<>();
            params.put("chnDtctMstId", entity.getChnDtctMstId());
            List<EntityChnDetectMastExcn> excnList = chnMapper.chnDetectMastExcnSelect(params);
            entity.setExcnList(excnList);
        }
    }

    @Override
    public List<EntityChnDetectMast> chnDetectMastSelect(String chnDtctMstId) {
        return chnDetectMastSelect(chnDtctMstId, null, null, null);
    }

    @Override
    public List<EntityChnDetectMast> chnDetectMastSelect(String chnDtctMstId, String cprsYr, String crtrYr, String chnDtctSno) {
        HashMap<String, Object> params = new HashMap<>();
        if (chnDtctMstId != null && !chnDtctMstId.isEmpty()) { params.put("chnDtctMstId", chnDtctMstId); }
        if (cprsYr       != null && !cprsYr.isEmpty())       { params.put("cprsYr", cprsYr); }
        if (crtrYr       != null && !crtrYr.isEmpty())       { params.put("crtrYr", crtrYr); }
        if (chnDtctSno   != null && !chnDtctSno.isEmpty())   { params.put("chnDtctSno", chnDtctSno); }
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        chnDetectMastBuildExcnList(entities);
        return entities;
    }

    @Override
    public EntityChnDetectMast chnDetectMastGet(String chnDtctMstId) {
        if (chnDtctMstId == null || chnDtctMstId.isEmpty()) {
            // throw new CdiException(CdiApiCode.ERR_BAD_REQUEST, "chnDtctMstId is required");
            return null;
        }
        List<EntityChnDetectMast> entities = chnDetectMastSelect(chnDtctMstId);
        if (entities.isEmpty()) {
            return null;
        }
        return entities.get(0);
    }

    @Override
    public  EntityChnDetectMast chnDetectMastGet(String cprsYr, String crtrYr, String chnDtctSno) {
        String chnDtctMstId = chnMapper.getChnDtctMstId(null, cprsYr, crtrYr, chnDtctSno);
        return chnDetectMastGet(chnDtctMstId);
    }

    // ====================================================================================================

    @Override
    public EntityChnDetectMast chnDetectMastRegist(EntityChnDetectMast entityRequest) {
        EntityChnDetectMast entity = chnDetectMastGet(entityRequest.getCprsYr(), entityRequest.getCrtrYr(), entityRequest.getChnDtctSno());
        if (entity == null) {
            //
            if (entityRequest.getLrmSyncYmd() == null) {
                entityRequest.setLrmSyncYmd(lrmMapper.getLatestLrmYmd());
            }
            if (entityRequest.getCrtEpno() == null) {
                entityRequest.setCrtEpno(entityRequest.getReqEpno());
            }
            if (entityRequest.getCrtIp() == null) {
                entityRequest.setCrtIp(entityRequest.getReqIp());
            }
            if (entityRequest.getChgEpno() == null) {
                entityRequest.setChgEpno(entityRequest.getReqEpno());
            }
            if (entityRequest.getChgIp() == null) {
                entityRequest.setChgIp(entityRequest.getReqIp());
            }
            chnMapper.chnDetectMastInsert(entityRequest);
            //
            if (entityRequest.getFailures() != null && !entityRequest.getFailures().isEmpty()) {
                List<String> rawFailures = entityRequest.getFailures();
                List<String> failures = new ArrayList<>(new HashSet<>(rawFailures));

                int batchSize = 1000;

                if (failures.size() < 17000){
                    for (int i = 0; i < failures.size(); i += batchSize) {
                        int end = Math.min(i + batchSize, failures.size());
                        List<String> batchFailures = failures.subList(i, end);
                        Map<String, Object> failsParams = new HashMap<>();
                        failsParams.put("cprsYr", entityRequest.getCprsYr());
                        failsParams.put("crtrYr", entityRequest.getCrtrYr());
                        failsParams.put("chnDtctSno", entityRequest.getChnDtctSno());
                        failsParams.put("chnDtctMstId", entityRequest.getChnDtctMstId());
                        failsParams.put("failures", batchFailures);
                        chnMapper.chnDetectMastFailsInsert(failsParams);
                    }
                }
            }
            //
            chnDetectMastExcnInsert(entityRequest.getChnDtctMstId(), ChnDetectExcnStep.READY);
            //
            entity = chnDetectMastGet(entityRequest.getChnDtctMstId());
        }
        return entity;
    }

    public boolean chnDetectMastRemove(String chnDtctMstId) {
        if (chnDtctMstId == null || chnDtctMstId.isEmpty()) {
            throw new CdiException(CdiApiCode.ERR_BAD_REQUEST, "chnDtctMstId is required");
        }
        EntityChnDetectMast entity = chnDetectMastGet(chnDtctMstId);
        if (entity == null) {
            throw new CdiException(CdiApiCode.ERR_DATA_NOT_FOUND, "Data Not Found for removal");
        }
        // remove related data
        rlxMapper.rlbChnDetectListRemoveByChnDtctMstId(chnDtctMstId);
        rlxMapper.rlbChnDetectTotalRemove(chnDtctMstId);
        // remove data
        pnuMapper.pnuDetectMpngRemove(chnDtctMstId);
        chnMapper.chnDetectContRemove(chnDtctMstId);
        chnMapper.chnDetectMastFileRemove(chnDtctMstId, null);
        chnMapper.chnDetectMastMpqdListRemove(chnDtctMstId);
        chnMapper.chnDetectMastFailsRemove(chnDtctMstId);
        // remove partitions
        pnuDetectMpngPartitionRemove(chnDtctMstId);
        chnDetectContPartitionRemove(chnDtctMstId);
        // remove excn
        chnMapper.chnDetectMastExcnRemove(chnDtctMstId, "0");
        // remove mast
        chnMapper.chnDetectMastRemove(chnDtctMstId);
        return true;
    }

    // ====================================================================================================

    @Override
    public int chnDetectMastExcnInsert(String chnDtctMstId, ChnDetectExcnStep excnStep) {
        return chnDetectMastExcnInsert(chnDtctMstId, excnStep, null);
    }

    public int chnDetectMastExcnInsert(String chnDtctMstId, ChnDetectExcnStep excnStep, Integer pgrt) {
        EntityChnDetectMastExcn entityExcn = new EntityChnDetectMastExcn();
        entityExcn.setChnDtctMstId(chnDtctMstId);
        entityExcn.setStep(excnStep);
        if (pgrt != null) {
            entityExcn.setExcnPgrt(Integer.toString(pgrt));
        }
        chnMapper.chnDetectMastExcnRemove(chnDtctMstId, entityExcn.getExcnStepCd());
        return chnMapper.chnDetectMastExcnInsert(entityExcn);
    }

    // ====================================================================================================

    @Override
    public int chnDetectMastExcnInsertError(String chnDtctMstId, String errCd, String errMsg) {
        EntityChnDetectMastExcn entityExcn = new EntityChnDetectMastExcn();
        entityExcn.setChnDtctMstId(chnDtctMstId);
        entityExcn.setExcnStepCd(EXCN_STEP_CD_ERROR);
        entityExcn.setExcnStep(EXCN_STEP_ERROR);
        entityExcn.setExcnPgrt(EXCN_PGRT_ERROR);
        entityExcn.setErrCd(errCd);
        entityExcn.setErrMsg(errMsg);
        return chnMapper.chnDetectMastExcnInsertError(entityExcn);
    }

    // ====================================================================================================

    @Override
    public void chnDetectMastExcnStepAll(String chnDtctMstId, String chnDtctId, String reqEpno, String reqIp) {
        String strMstId = "[" +  chnDtctMstId + "]";
        log.info(strMstId + " - chnDetectMastExcnStepAll started");
        
        EntityChnDetectMast entity = chnDetectMastGet(chnDtctMstId);
        if (entity == null) {
            throw new CdiException(CdiApiCode.ERR_DATA_NOT_FOUND, "Entity not found: " + chnDtctMstId);
        }

        try {
            kamcoCdsPipelineUpsert(chnDtctId);
        } catch (Exception e) {
            String errMsg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            log.error(strMstId + " - chnDetectMastExcnStepAll upsert failed: " + errMsg, e);
            chnDetectMastExcnInsert(chnDtctMstId, ChnDetectExcnStep.READY);
            chnDetectMastExcnInsertError(chnDtctMstId, String.valueOf(CdiApiCode.ERR_UNKNOWN.getCode()), errMsg);
            throw e;
        }

        try {
            // 1. READY
            kamcoCdsPipelineUpdate(chnDtctId, ChnDetectExcnStep.READY, "RUNNING");
            chnDetectMastActionExcnStep(chnDtctMstId, ChnDetectExcnStep.READY, reqEpno, reqIp);
            kamcoCdsPipelineUpdate(chnDtctId, ChnDetectExcnStep.READY, "DONE");

            // 2. LOAD
            // LOAD step returns the processed feature count.
            int count = excnStepLoad(entity, chnDtctId);
            chnDetectMastExcnInsert(chnDtctMstId, ChnDetectExcnStep.LOAD);

            // 3. MPNG
            // Total Count: count * 2
            // Estimated Time: (1.5h / 5,000,000) * count * 2
            long mpngTotal = (long) count * 2;
            long mpngTimeMs = (long) ((5400.0 / 5000000.0) * mpngTotal * 1000.0);
            runWithProgress(chnDtctId, ChnDetectExcnStep.MPNG, mpngTotal, mpngTimeMs, () -> {
                chnDetectMastActionExcnStep(chnDtctMstId, ChnDetectExcnStep.MPNG, reqEpno, reqIp);
            });

            // 4. NAT_PROP
            // Total Count: 1,100,000 (assumed)
            // Total Time: 20 minutes
            long natPropTotal = 1100000L;
            long natPropTimeMs = 20 * 60 * 1000L;
            runWithProgress(chnDtctId, ChnDetectExcnStep.NAT_PROP, natPropTotal, natPropTimeMs, () -> {
                chnDetectMastActionExcnStep(chnDtctMstId, ChnDetectExcnStep.NAT_PROP, reqEpno, reqIp);
            });

            // 5. DONE
            // Total Count: rlb_dtct_cnt + 1,100,000
            // Total Time: 1.5 hours
            entity = chnDetectMastGet(chnDtctMstId); // Refresh to get rlbDtctCnt
            long rlbDtctCnt = 0;
            try {
                if (entity.getRlbDtctCnt() != null) rlbDtctCnt = Long.parseLong(entity.getRlbDtctCnt());
            } catch (Exception ignore) {}
            long doneTotal = rlbDtctCnt + 1100000L;
            long doneTimeMs = 5400 * 1000L;
            runWithProgress(chnDtctId, ChnDetectExcnStep.DONE, doneTotal, doneTimeMs, () -> {
                chnDetectMastActionExcnStep(chnDtctMstId, ChnDetectExcnStep.DONE, reqEpno, reqIp);
            });

            log.info(strMstId + " - chnDetectMastExcnStepAll completed");
        } catch (Exception e) {
            String errCd = (e instanceof CdiException)
                ? String.valueOf(((CdiException) e).getCode())
                : String.valueOf(CdiApiCode.ERR_UNKNOWN.getCode());
            String errMsg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            log.error(strMstId + " - chnDetectMastExcnStepAll failed: " + errMsg, e);
            if (errMsg.length() > 900) {
                errMsg = errMsg.substring(0, 900);
            }
            kamcoCdsPipelineUpdateError(chnDtctId);
            chnDetectMastExcnInsertError(chnDtctMstId, errCd, errMsg);
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException(e);
        }
    }

    private void kamcoCdsPipelineUpsert(String chnDtctId) {
        if (chnDtctId == null || chnDtctId.isEmpty()) return;
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctId", chnDtctId);
        params.put("now", LocalDateTime.now());
        kamcoCdsMapper.upsertPipelineStatus(params);
    }

    private void kamcoCdsPipelineUpdate(String chnDtctId, ChnDetectExcnStep step, String status) {
        kamcoCdsPipelineUpdateDetail(chnDtctId, step, status, 1, "DONE".equals(status) ? 1 : 0, "DONE".equals(status) ? 100 : 0, 0);
    }
    
    @FunctionalInterface
    private interface PipelineTask {
        void run();
    }

    private void kamcoCdsPipelineUpdateDetail(String chnDtctId, ChnDetectExcnStep step, String status, long totalCount, long processedCount, double progressRate, long estimatedTimeSec) {
        if (chnDtctId == null || chnDtctId.isEmpty()) return;
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctId", chnDtctId);
        params.put("step", step.getId());
        params.put("status", status);
        params.put("totalCount", totalCount);
        params.put("processedCount", processedCount);
        params.put("progressRate", progressRate);
        params.put("estimatedTimeSec", estimatedTimeSec);
        params.put("now", LocalDateTime.now());
        kamcoCdsMapper.updatePipelineStatusColumn(params);
    }

    private void runWithProgress(String chnDtctId, ChnDetectExcnStep step, long totalCount, long expectedTimeMs, PipelineTask task) {
        AtomicBoolean isFinished = new AtomicBoolean(false);
        Thread progressTracker = new Thread(() -> {
            long startTime = System.currentTimeMillis();
            while (!isFinished.get()) {
                long elapsed = System.currentTimeMillis() - startTime;
                
                double percent = (double) (elapsed * 100) / expectedTimeMs;
                if (percent > 99.0) percent = 99.0;
                
                long currentCount = (long) (totalCount * percent / 100.0);
                long estTimeSec = (long) (Math.max(0, expectedTimeMs - elapsed) / 1000.0);

                kamcoCdsPipelineUpdateDetail(chnDtctId, step, "RUNNING", totalCount, currentCount, percent, estTimeSec);

                try {
                    Thread.sleep(5000); // 5 seconds interval
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        kamcoCdsPipelineUpdateDetail(chnDtctId, step, "RUNNING", totalCount, 0, 0, expectedTimeMs / 1000);
        progressTracker.start();

        try {
            task.run();
        } finally {
            if (isFinished.compareAndSet(false, true)) {
                progressTracker.interrupt();
                kamcoCdsPipelineUpdateDetail(chnDtctId, step, "DONE", totalCount, totalCount, 100, 0);
            }
        }
    }

    private void kamcoCdsPipelineUpdateError(String chnDtctId) {
        if (chnDtctId == null || chnDtctId.isEmpty()) return;
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctId", chnDtctId);
        params.put("now", LocalDateTime.now());
        kamcoCdsMapper.updatePipelineStatusError(params);
    }

    @Override
    public EntityChnDetectMast chnDetectMastActionExcnStep(String chnDtctMstId, String excnStepCd, String reqEpno, String reqIp) {
        ChnDetectExcnStep excnStep = ChnDetectExcnStep.FromCode(Integer.parseInt(excnStepCd));
        return chnDetectMastActionExcnStep(chnDtctMstId, excnStep, reqEpno, reqIp);
    }

    @Override
    public EntityChnDetectMast chnDetectMastActionExcnStep(String chnDtctMstId, ChnDetectExcnStep excnStep, String reqEpno, String reqIp) {
        EntityChnDetectMast entity = chnDetectMastGet(chnDtctMstId);
        if (entity == null) {
            throw new CdiException(CdiApiCode.ERR_DATA_NOT_FOUND, "Entity not found for step execution");
        }
        entity.setReqEpno(reqEpno);
        entity.setReqIp(reqIp);
        switch (excnStep) {
        case READY:
            excnStepReady(entity, true);
            chnDetectMastExcnInsert(chnDtctMstId, excnStep);
            break;
        case LOAD:
            excnStepLoad(entity, null);
            chnDetectMastExcnInsert(chnDtctMstId, excnStep);
            break;
        case MPNG:
            excnStepMpng(entity);
            chnDetectMastExcnInsert(chnDtctMstId, excnStep);
            break;
        case NAT_PROP:
            excnStepNatProp(entity);
            // chnDetectMastExcnInsert handled inside
            break;
        case DONE:
            excnStepDone(entity);
            // chnDetectMastExcnInsert handled inside
            break;
        default:
             throw new CdiException(CdiApiCode.ERR_INTERNAL_LOGIC, "Invalid Execution Step: " + excnStep);
        }
        // chnDetectMastExcnInsert(chnDtctMstId, excnStep);
        entity = chnDetectMastGet(chnDtctMstId);
        return entity;
    }

    // ====================================================================================================
    // ====================================================================================================

    void excnStepReady(EntityChnDetectMast entity, boolean removeExistingData) {
        String chnDtctMstId = entity.getChnDtctMstId();
        if (removeExistingData) {
            // remove related data
            rlxMapper.rlbChnDetectListRemoveByChnDtctMstId(chnDtctMstId);
            rlxMapper.rlbChnDetectTotalRemove(chnDtctMstId);
            // remove data
            pnuMapper.pnuDetectMpngRemove(chnDtctMstId);
            chnMapper.chnDetectContRemove(chnDtctMstId);
            chnMapper.chnDetectMastFileRemove(chnDtctMstId, null);
        }
        chnDetectContPartitionCheckAndCreate(entity, true);
        pnuDetectMpngPartitionCheckAndCreate(entity, true);
    }

    int excnStepLoad(EntityChnDetectMast entity, String chnDtctId) {
        String chnDtctMstId = entity.getChnDtctMstId();
        log.info("[{}] excnStepLoad started", chnDtctMstId);
        int count = chnDetectMastLoadFiles(entity, chnDtctId);
        chnMapper.chnDetectMastUpdateChnDtctCnt(chnDtctMstId);
        log.info("[{}] excnStepLoad completed : {}", chnDtctMstId, count);
        kamcoCdsPipelineUpdateDetail(entity.getChnDtctId(), ChnDetectExcnStep.LOAD, "DONE", count, count, 100, 0);
        return count;
    }

    void excnStepMpng(EntityChnDetectMast entity) {
        String chnDtctMstId = entity.getChnDtctMstId();
        log.info("[{}] excnStepMpng started", chnDtctMstId);
        pnuDetectMpngPartitionCheckAndCreate(entity, true);
        pnuMapper.pnuDetectMpngRemove(chnDtctMstId);
        int ret = pnuMapper.pnuDetectMpngBuild(entity);
        chnMapper.chnDetectMastUpdatePnuMpngCnt(chnDtctMstId);
        log.info("[{}] excnStepMpng completed : {}", chnDtctMstId, ret);
    }

    @Override
    @Transactional("kamcoCdsTransactionManager")
    public void insertKamcoCdsTbPnu(String chnDtctId) {
        try {
            if (chnDtctId != null && !chnDtctId.isEmpty()) {
                List<Map<String, Object>> kamcoList = kamcoCdsMapper.selectGeoUidsBySlUid(chnDtctId);
                if (kamcoList != null && !kamcoList.isEmpty()) {
                    Map<String, Long> uidToGeo = new HashMap<>();
                    for (Map<String, Object> k : kamcoList) {
                        try {
                            String resultUid = String.valueOf(k.get("result_uid"));
                            Long geoUid = ((Number) k.get("geo_uid")).longValue();
                            uidToGeo.put(resultUid, geoUid);
                        } catch (Exception ignore) {
                            // ignore cast exception if null or not number
                        }
                    }

                    Map<String, Object> params = new HashMap<>();
                    params.put("chnDtctId", chnDtctId);
                    params.put("limit", 100000000);
                    params.put("offset", 0);
                    List<EntityPnuDetectMpng> mpngList = pnuMapper.pnuDetectMpngSelect(params);

                    java.util.Set<String> existingPnus = new java.util.HashSet<>();
                    List<com.innopam.kcd.cdi.entity.EntityRlbChnDetectList> dtctList = rlxMapper.rlbChnDetectListSelect(params);
                    if (dtctList != null) {
                        for (com.innopam.kcd.cdi.entity.EntityRlbChnDetectList rlb : dtctList) {
                            if (rlb.getPnu() != null) {
                                existingPnus.add(rlb.getPnu());
                            }
                        }
                    }

                    List<Map<String, Object>> tbPnuBatch = new ArrayList<>();
                    java.util.Set<String> assetResultUidsSet = new java.util.HashSet<>();
                    for (EntityPnuDetectMpng mpng : mpngList) {
                        String resultUid = mpng.getChnDtctObjtId();
                        Long geoUid = uidToGeo.get(resultUid);
                        if (geoUid != null) {
                            Map<String, Object> item = new HashMap<>();
                            item.put("geo_uid", geoUid);
                            item.put("result_uid", resultUid);
                            item.put("pnu", mpng.getPnu());
                            // item.put("rmk", existingPnus.contains(mpng.getPnu()) ? "Y" : "N");
                            tbPnuBatch.add(item);

                            if (resultUid != null && !resultUid.isEmpty() && existingPnus.contains(mpng.getPnu())) {
                                assetResultUidsSet.add(resultUid);
                            }
                        }
                    }

                    if (!tbPnuBatch.isEmpty()) {
                        int batchSize = 2000;
                        for (int i = 0; i < tbPnuBatch.size(); i += batchSize) {
                            int end = Math.min(i + batchSize, tbPnuBatch.size());
                            kamcoCdsMapper.insertTbPnuBatch(tbPnuBatch.subList(i, end));
                        }
                        log.info("[{}] excnStepMpng kamco_cds tb_pnu inserted : {}", chnDtctId, tbPnuBatch.size());
                    }

                    if (!assetResultUidsSet.isEmpty()) {
                        List<String> assetResultUids = new ArrayList<>(assetResultUidsSet);
                        int batchSize = 2000;
                        for (int i = 0; i < assetResultUids.size(); i += batchSize) {
                            int end = Math.min(i + batchSize, assetResultUids.size());
                            kamcoCdsMapper.updateTbMapSheetAnalDataInferenceGeomAssetBatch(assetResultUids.subList(i, end));
                        }
                        log.info("[{}] excnStepMpng kamco_cds is_asset updated : {}", chnDtctId, assetResultUids.size());
                    }
                }
            }
        } catch (Exception e) {
            log.error("[{}] excnStepMpng kamco_cds tb_pnu insert error: {}", chnDtctId, e.getMessage());
            throw new CdiException(CdiApiCode.ERR_INTERNAL_LOGIC, "kamco_cds tb_pnu insert error: " + e.getMessage());
        }
    }

    // ====================================================================================================

// <<<<<<< HEAD
// =======
//     void excnStepJoin(EntityChnDetectMast entity) {
//         String pnuSyncYmd = rlxMapper.rlaLdgrBasMastLatestSyncYmd();
//         String chnDtctMstId = entity.getChnDtctMstId();
//         String reqEpno = entity.getReqEpno();
//         String reqIp = entity.getReqIp();
//         rlxService.chnRlbChnDetectListBuild(pnuSyncYmd, chnDtctMstId, reqEpno, reqIp);
//     }

// >>>>>>> 9863f00 (사용안하는 매퍼 삭제)
    void excnStepNatProp(EntityChnDetectMast entity) {
        String chnDtctMstId = entity.getChnDtctMstId();
        String reqEpno = entity.getReqEpno();
        String reqIp = entity.getReqIp();
        String pnuSyncYmd = java.time.LocalDate.now().toString().replaceAll("-", "");
        String latestPnuSyncYmd = rlxMapper.rlaLdgrBasMastLatestSyncYmd();

        // 4. 국유재산 DB 가져오기 {75%}
        chnDetectMastExcnInsert(chnDtctMstId, ChnDetectExcnStep.NAT_PROP, 75);
        if (latestPnuSyncYmd == null || latestPnuSyncYmd.isEmpty() || !pnuSyncYmd.equals(latestPnuSyncYmd)) {
            rlxService.chnRlaLdgrBasSyncFrom();
        }

        log.info("[{}] excnStepNatProp started", chnDtctMstId);

        // 5. 국유재산 DB와 mpng 매핑 (pg : rlb_chn_dtct_*) {85%}
        chnDetectMastExcnInsert(chnDtctMstId, ChnDetectExcnStep.NAT_PROP, 85);
        rlxService.chnRlbChnDetectListBuild(pnuSyncYmd, chnDtctMstId, reqEpno, reqIp);
        chnMapper.chnDetectMastUpdateRlbDtctCnt(chnDtctMstId);
        rlxService.chnRlbChnDetectTotalBuild(chnDtctMstId, reqEpno, reqIp);

        log.info("[{}] excnStepNatProp completed", chnDtctMstId);
    }

    void excnStepDone(EntityChnDetectMast entity) {
        String chnDtctMstId = entity.getChnDtctMstId();
        String chnDtctId = entity.getChnDtctId();
        rlxMapper.rlbChnDetectTotalRemove(chnDtctMstId);
        rlxMapper.rlbChnDetectTotalBuild(chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());
        String pnuSyncYmd = java.time.LocalDate.now().toString().replaceAll("-", "");

        // 7-a. 제외/실패 도엽 데이터를 pg 에서 먼저 생성 (mpqd_no 보정 결과 활용)
        if (Boolean.TRUE.equals(entity.getIsNationwide())) {
            rlxService.chnRlbChnDetectListBuildExcludedAreaInPg(pnuSyncYmd, chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());
            rlxService.chnRlbChnDetectListBuildFailsInPg(pnuSyncYmd, chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());
        }

        rlxService.chnRlbChnDetectListSyncInto(pnuSyncYmd, chnDtctMstId);
        rlxService.chnRlbChnDetectTotalSyncInto(chnDtctMstId);

        insertKamcoCdsTbPnu(chnDtctId);

        // 7-b. 변화없음 데이터 생성은 그대로 오라클에서 수행 (대용량 단순 INSERT)
        if (Boolean.FALSE.equals(entity.getIsNationwide())) {
            rlxService.chnRlbChnDetectListUpdatePrevToCurrentInOracle(pnuSyncYmd, chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());
            rlxService.chnRlbChnDetectListUpdatePrevToCurrentInPg(pnuSyncYmd, chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());
        }
        rlxService.chnRlbChnDetectListBuildNoChangeInOracle(pnuSyncYmd, chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());

        // 8. shp 파일 복사 to Geoserver
        rlxService.chnRlbShpFileCopyToGeoserver(chnDtctId, entity.getCrtEpno(), entity.getCrtIp());
        rlxService.chnRlbShpFileCopyToGeoserverFromKamco(chnDtctId, entity.getCrtEpno(), entity.getCrtIp());
        chnDetectMastExcnInsert(chnDtctMstId, ChnDetectExcnStep.DONE, 100);
    }

    // ====================================================================================================
    // ====================================================================================================

    void chnDetectContPartitionCheckAndCreate(EntityChnDetectMast entity, boolean createIfNotExists) {
        String chnDtctMstId = entity.getChnDtctMstId();
        String partitionTableName = chnDetectConfig.tableNameChnDetectCont + "_" + chnDtctMstId;
        ArrayList<String> partitions = postgresMapper.selectPartitionNamesOfTableName(chnDetectConfig.tableNameChnDetectCont);
        boolean partitionExists = 0 <= partitions.indexOf(partitionTableName);
        if (!partitionExists && createIfNotExists) {
            chnMapper.chnDetectContPartitionCreate(chnDtctMstId);
            log.info("[{}] Created partition table: {}", chnDtctMstId, partitionTableName);
        }
    }
    void chnDetectContPartitionRemove(String chnDtctMstId) {
        chnMapper.chnDetectContPartitionRemove(chnDtctMstId);
    }

    // ====================================================================================================

    void pnuDetectMpngPartitionCheckAndCreate(EntityChnDetectMast entity, boolean createIfNotExists) {
        String chnDtctMstId = entity.getChnDtctMstId();
        String partitionTableName = chnDetectConfig.tableNamePnuDetectMpng + "_" + chnDtctMstId;
        ArrayList<String> partitions = postgresMapper.selectPartitionNamesOfTableName(chnDetectConfig.tableNamePnuDetectMpng);
        boolean partitionExists = 0 <= partitions.indexOf(partitionTableName);
        if (!partitionExists && createIfNotExists) {
            pnuMapper.pnuDetectMpngPartitionCreate(chnDtctMstId);
            log.info("[{}] Created partition table: {}", chnDtctMstId, partitionTableName);
        }
    }

    void pnuDetectMpngPartitionRemove(String chnDtctMstId) {
        pnuMapper.pnuDetectMpngPartitionRemove(chnDtctMstId);
    }

    // ====================================================================================================
    // ====================================================================================================

    int chnDetectMastLoadFiles(EntityChnDetectMast entity, String chnDtctId) {
        String sysPathNm = chnDetectConfig.getSysPath(entity.getPathNm());
        chnDetectContPartitionCheckAndCreate(entity, true);
        int countTotal = 0;
        List<String> mpqdNos = new ArrayList<>();
        try {
            boolean bInsert = true;
            boolean useShp = true;
            chnMapper.chnDetectMastFileRemove(entity.getChnDtctMstId(), null);
            File[] dirs = new File(sysPathNm).listFiles();
            int totalDirs = 0;
            if (dirs != null) {
                for (File f : dirs) if (f.isDirectory() && !f.getName().equalsIgnoreCase("merge")) totalDirs++;
            }
            int currentDir = 0;

            if (dirs != null) {
                for (File dir : dirs) {
                    if (Files.isDirectory(dir.toPath())) {
                        String name = FileHelper.GetName(dir.getName()).toLowerCase();
                        if (name.equals("merge")) {
                            continue;
                        }
                        currentDir++;
                        if (chnDtctId != null) {
                            long totalEstimatedCount = (long) (totalDirs * (4500000.0 / 17000.0));
                            long currentEstimatedCount = (long) (currentDir * (4500000.0 / 17000.0));
                            
                            double percent = (double) currentDir / totalDirs * 100.0;
                            if (percent > 99.0) percent = 99.0;
                            long estTimeSec = (long) ((1200.0 / 17000.0) * (totalDirs - currentDir));
                            kamcoCdsPipelineUpdateDetail(chnDtctId, ChnDetectExcnStep.LOAD, "RUNNING", totalEstimatedCount, currentEstimatedCount, percent, estTimeSec);
                        }
                        mpqdNos.add(dir.getName());
                        File[] files = dir.listFiles();
                        if (files != null) {
                            for (File file : files) {
                                int count = chnDetectMastLoadFile(entity, dir, file, bInsert, useShp, countTotal);
                                countTotal += count;
                            }
                        }
                    } else {
                        // File in root
                        int count = chnDetectMastLoadFile(entity, null, dir, bInsert, useShp, countTotal);
                        countTotal += count;
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        if (!mpqdNos.isEmpty()) {
            chnMapper.chnDetectMastMpqdListRemove(entity.getChnDtctMstId());
            int batchSize = 2000;
            for (int i = 0; i < mpqdNos.size(); i += batchSize) {
                int end = Math.min(i + batchSize, mpqdNos.size());
                List<String> subList = mpqdNos.subList(i, end);
                Map<String, Object> params = new HashMap<>();
                params.put("cprsYr", entity.getCprsYr());
                params.put("crtrYr", entity.getCrtrYr());
                params.put("chnDtctSno", entity.getChnDtctSno());
                params.put("chnDtctMstId", entity.getChnDtctMstId());
                params.put("mpqdNos", subList);
                chnMapper.chnDetectMastMpqdListInsert(params);
            }
        }
        return countTotal;
    }

    int chnDetectMastLoadFile(EntityChnDetectMast entity, File dir, File file, boolean bInsert, boolean useShp, int countTotal) {
        String chnDtctMstId = entity.getChnDtctMstId();
        String ext = FileHelper.GetExt(file.getName()).toLowerCase();
        int count = 0;
        if (true
            && !ext.equals("geojson")
            && !ext.equals("shp")
        ) {
            return count;
        }
        if (!useShp && ext.equals("geojson")) {
            log.info("[{}] - File: {}, Size: {}", chnDtctMstId, file.getName(), file.length());
            count = readGeoJson(entity, file.getAbsolutePath(), bInsert);
            log.info("[{}] - File: {}, Size: {}, count: {}", chnDtctMstId, file.getName(), file.length(), count);
            if (count >= 0) {
                chnDetectMastFileInsert(entity, dir, file, ext, count);
            }
        }
        if (useShp && ext.equals("shp")) {
            log.info("[{}] - File: {}, Size: {}", chnDtctMstId, file.getName(), file.length());
            count = readShp(entity, file.getAbsolutePath(), bInsert);
            log.info("[{}] - File: {}, Size: {}, count: {}", chnDtctMstId, file.getName(), file.length(), count);
            if (count >= 0) {
                chnDetectMastFileInsert(entity, dir, file, ext, count);
            }
        }
        return count;
    }

    // ====================================================================================================

    void chnDetectMastFileInsert(EntityChnDetectMast entity, File dir, File file, String  ext, int count) {
        String appPathNm = entity.getPathNm();
        if (dir != null) {
            appPathNm += "/" + dir.getName();
        }
        appPathNm += "/" + file.getName();
        EntityChnDetectMastFile fileEntity = new EntityChnDetectMastFile();
        fileEntity.setChnDtctMstId(entity.getChnDtctMstId());
        fileEntity.setRsltPthNm(appPathNm);
        fileEntity.setRsltExt(ext);
        fileEntity.setRsltCnt(Integer.toString(count));
        chnMapper.chnDetectMastFileInsert(fileEntity);
    }

    // ====================================================================================================

    String getClsCd(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        if (chnDetectClsCdCache == null) {
            HashMap<String, Object> params = new HashMap<>();
            params.put("cls", "ChnDetectClsCd");
            chnDetectClsCdCache = chnMapper.chnDetectCodeSelect(params);
        }

        // 1. Direct search (id or code)
        for (EntityChnDetectCode code : chnDetectClsCdCache) {
            if (code.getCodeId().equalsIgnoreCase(id) || code.getCode().equals(id)) {
                return code.getCode();
            }
        }
        return null;
    }

    String getChnCd(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        if (chnDetectCdCache == null) {
            HashMap<String, Object> params = new HashMap<>();
            params.put("cls", "ChnDetectCd");
            chnDetectCdCache = chnMapper.chnDetectCodeSelect(params);
        }
        for (EntityChnDetectCode code : chnDetectCdCache) {
            if (code.getCodeId().equalsIgnoreCase(id)) {
                return code.getCode();
            }
        }
        return null;
    }

    String getChnCd(EntityChnDetectCont cont) {
        String bfClsCd = cont.getBfClsCd();
        String afClsCd = cont.getAfClsCd();
        String chnCd = null;
        if (bfClsCd != null && afClsCd != null) {
            if (bfClsCd.equals(afClsCd)) {
                chnCd = getChnCd("chn_area");
            } else {
                chnCd = getChnCd("chn_class");
            }
        } else {
            if (bfClsCd == null || afClsCd == null) {
                chnCd = getChnCd("cant_dtct");
            } else {
                chnCd = getChnCd("chn_class");
            }
        }
        return chnCd;
    }

    // ====================================================================================================

    int readGeoJson(EntityChnDetectMast entity, String pathNm, boolean bInsert) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(pathNm));
            JsonNode features = root.get("features");
            int count = 0;
            int batchSize = 1000;
            boolean batch = true;
            ArrayList<EntityChnDetectCont> list = new ArrayList<>();
            for (JsonNode feature : features) {
                EntityChnDetectCont cont = jsonNodeToDetectCont(entity, feature);
                if (bInsert) {
                    if (batch) {
                        list.add(cont);
                        if (batchSize <= list.size()) {
                            chnMapper.chnDetectContInsertList(list);
                            count += list.size();
                            list.clear();
                        }
                    } else {
                        chnMapper.chnDetectContInsert(cont);
                        count++;
                    }
                }
            }
            if (batch && !list.isEmpty()) {
                chnMapper.chnDetectContInsertList(list);
                count += list.size();
                list.clear();
            }
            return count;
        } catch (Exception e) {
            log.error(e.getMessage());
            return -1;
        }
    }

    String nodeToString(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        return node.asText();
    }

    EntityChnDetectCont jsonNodeToDetectCont(EntityChnDetectMast entity, JsonNode feature) {
        try {
            GeoJsonReader geoJsonReader = new GeoJsonReader();
            JsonNode properties = feature.get("properties");
            JsonNode geometryNode = feature.get("geometry");
            String geometryStr = geometryNode.toString();
            Geometry geometry = geoJsonReader.read(geometryStr);
            EntityChnDetectCont cont = new EntityChnDetectCont();
            cont.setChnDtctMstId    (entity.getChnDtctMstId());

            cont.setCprsYr          (nodeToString(properties.get("cprs_yr")));
            if (cont.getCprsYr() == null) { cont.setCprsYr(nodeToString(properties.get("before_yr"))); }
            if (cont.getCprsYr() == null) { cont.setCprsYr(nodeToString(properties.get("before_yea"))); }
            if (cont.getCprsYr() == null) { cont.setCprsYr(nodeToString(properties.get("input1"))); }
            if (cont.getCprsYr() == null) { cont.setCprsYr(entity.getCprsYr()); }

            cont.setCrtrYr          (nodeToString(properties.get("crtr_yr")));
            if (cont.getCrtrYr() == null) { cont.setCrtrYr(nodeToString(properties.get("after_yr"))); }
            if (cont.getCrtrYr() == null) { cont.setCrtrYr(nodeToString(properties.get("after_year"))); }
            if (cont.getCrtrYr() == null) { cont.setCrtrYr(nodeToString(properties.get("input2"))); }
            if (cont.getCrtrYr() == null) { cont.setCrtrYr(entity.getCrtrYr()); }

            cont.setChnDtctSno      (entity.getChnDtctSno());

            cont.setMpqdNo          (nodeToString(properties.get("map_id")));

            cont.setChnDtctId       (entity.getChnDtctId());

            cont.setChnDtctObjtId   (nodeToString(properties.get("uid")));
            if (cont.getChnDtctObjtId() == null) { cont.setChnDtctObjtId(nodeToString(properties.get("id"))); }

            cont.setChnDtctPolygon  (geometry.toText());

            cont.setChnDtctSqms     (nodeToString(properties.get("area")));

            cont.setChnDtctJson     (nodeToString(properties.get("class")));

            cont.setChnDtctProb     (nodeToString(properties.get("chn_dtct_p")));
            if (cont.getChnDtctProb() == null) { cont.setChnDtctProb(nodeToString(properties.get("cd_prob"))); }
            if (cont.getChnDtctProb() == null) { cont.setChnDtctProb(nodeToString(properties.get("probabilit"))); }

            cont.setBfClsCd         (getClsCd(nodeToString(properties.get("bf_cls_cd"))));
            if (cont.getBfClsCd() == null) { cont.setBfClsCd(getClsCd(nodeToString(properties.get("before_c")))); }

            cont.setBfClsCd         (getClsCd(nodeToString(properties.get("before_c"))));
            cont.setBfClsProb       (nodeToString(properties.get("bf_cls_pro")));
            if (cont.getBfClsProb() == null) { cont.setBfClsProb(nodeToString(properties.get("before_p"))); }

            cont.setAfClsCd         (getClsCd(nodeToString(properties.get("af_cls_cd"))));
            if (cont.getAfClsCd() == null) { cont.setAfClsCd(getClsCd(nodeToString(properties.get("after_c")))); }

            cont.setAfClsProb       (nodeToString(properties.get("af_cls_pro")));
            if (cont.getAfClsProb() == null) { cont.setAfClsProb(nodeToString(properties.get("after_p"))); }

            if (cont.getChnCd() == null) {
                cont.setChnCd       (getChnCd(cont));
            }
            cont.setCrtEpno         (entity.getCrtEpno());
            cont.setCrtIp           (entity.getCrtIp());
            return cont;
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return null;
    }

    // ====================================================================================================

    int readShp(EntityChnDetectMast entity, String pathNm, boolean bInsert) {
        try {
            File file = new File(pathNm);
            FileDataStore store = FileDataStoreFinder.getDataStore(file);
            SimpleFeatureSource featureSource = store.getFeatureSource();
            int count = 0;
            int batchSize = 1000;
            boolean batch = true;
            ArrayList<EntityChnDetectCont> list = new ArrayList<>();
            try (SimpleFeatureIterator iterator = featureSource.getFeatures().features()) {
                while (iterator.hasNext()) {
                    SimpleFeature feature = iterator.next();
                    EntityChnDetectCont cont = featureToDetectCont(entity, feature);
                    if (bInsert) {
                        if (batch) {
                            list.add(cont);
                            if (batchSize <= list.size()) {
                                chnMapper.chnDetectContInsertList(list);
                                count += list.size();
                                list.clear();
                            }
                        } else {
                            chnMapper.chnDetectContInsert(cont);
                            count++;
                        }
                    }
                }
                if (batch && !list.isEmpty()) {
                    chnMapper.chnDetectContInsertList(list);
                    count += list.size();
                    list.clear();
                }
            }
            store.dispose();
            return count;
        } catch (Exception e) {
            log.error(e.getMessage());
            return -1;
        }
    }

    String featureGetString(SimpleFeature f, String key) {
        Object v = f.getAttribute(key);
        return v != null ? v.toString() : null;
    }

    EntityChnDetectCont featureToDetectCont(EntityChnDetectMast entity, SimpleFeature feature) {
        Geometry geometry = (Geometry) feature.getAttribute("the_geom");
        EntityChnDetectCont cont = new EntityChnDetectCont();
        cont.setChnDtctMstId    (entity.getChnDtctMstId());

        cont.setCprsYr          (featureGetString(feature, "cprs_yr"));
        if (cont.getCprsYr() == null) { cont.setCprsYr(featureGetString(feature, "before_yr")); }
        if (cont.getCprsYr() == null) { cont.setCprsYr(featureGetString(feature, "before_yea")); }
        if (cont.getCprsYr() == null) { cont.setCprsYr(featureGetString(feature, "input1")); }
        if (cont.getCprsYr() == null) { cont.setCprsYr(entity.getCprsYr()); }

        cont.setCrtrYr          (featureGetString(feature, "crtr_yr"));
        if (cont.getCrtrYr() == null) { cont.setCrtrYr(featureGetString(feature, "after_yr")); }
        if (cont.getCrtrYr() == null) { cont.setCrtrYr(featureGetString(feature, "after_year")); }
        if (cont.getCrtrYr() == null) { cont.setCrtrYr(featureGetString(feature, "input2")); }
        if (cont.getCrtrYr() == null) { cont.setCrtrYr(entity.getCrtrYr()); }

        cont.setChnDtctSno      (entity.getChnDtctSno());

        cont.setMpqdNo          (featureGetString(feature, "map_id"));

        cont.setChnDtctId       (entity.getChnDtctId());

        cont.setChnDtctObjtId   (featureGetString(feature, "uid"));

        cont.setChnDtctPolygon  (geometry.toText());

        cont.setChnDtctSqms     (featureGetString(feature, "area"));

        cont.setChnDtctJson     (featureGetString(feature, "class"));

        cont.setChnDtctProb     (featureGetString(feature, "chn_dtct_p"));
        if (cont.getChnDtctProb() == null) { cont.setChnDtctProb(featureGetString(feature, "cd_prob")); }
        if (cont.getChnDtctProb() == null) { cont.setChnDtctProb(featureGetString(feature, "probabilit")); }

        cont.setBfClsCd         (getClsCd(featureGetString(feature, "bf_cls_cd")));
        if (cont.getBfClsCd() == null) { cont.setBfClsCd(getClsCd(featureGetString(feature, "before_c"))); }

        cont.setBfClsProb       (featureGetString(feature, "bf_cls_pro"));
        if (cont.getBfClsProb() == null) { cont.setBfClsProb(featureGetString(feature, "before_p")); }

        cont.setAfClsCd         (getClsCd(featureGetString(feature, "af_cls_cd")));
        if (cont.getAfClsCd() == null) { cont.setAfClsCd(getClsCd(featureGetString(feature, "after_c"))); }

        cont.setAfClsProb       (featureGetString(feature, "af_cls_pro"));
        if (cont.getAfClsProb() == null) { cont.setAfClsProb(featureGetString(feature, "after_p")); }

        if (cont.getChnCd() == null) {
            cont.setChnCd       (getChnCd(cont));
        }

        cont.setCrtEpno         (entity.getCrtEpno());
        cont.setCrtIp           (entity.getCrtIp());
        return cont;
    }

    // ====================================================================================================
    // ====================================================================================================

    @Override
    public List<EntityChnDetectCont> chnDetectContSelect(String chnDtctMstId, Integer pageIndex, Integer pageSize) {
        pageIndex = pageIndex != null ? pageIndex : 0;
        pageSize  = pageSize  != null ? pageSize  : 10;
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        params.put("limit", pageSize);
        params.put("offset", pageIndex * pageSize);
        List<EntityChnDetectCont> entities = chnMapper.chnDetectContSelect(params);
        return entities;
    }

    @Override
    public List<EntityChnDetectCont> chnDetectContSelectByPnu(String chnDtctMstId, String pnu) {
        List<EntityChnDetectCont> entities = chnMapper.chnDetectContSelectByPnu(chnDtctMstId, pnu);
        return entities;
    }

// <<<<<<< HEAD
// =======
//     @Override
//     public List<EntityChnDetectCont> chnDetectContSelectByUuid(String chnDtctId, String chnDtctObjtId, Integer pageIndex, Integer pageSize) {
//         pageIndex = pageIndex != null ? pageIndex : 0;
//         pageSize  = pageSize  != null ? pageSize  : 10;
//         Map<String, Object> params = new HashMap<>();
//         params.put("chnDtctId", chnDtctId);
//         params.put("chnDtctObjtId", chnDtctObjtId);
//         params.put("limit", pageSize);
//         params.put("offset", pageIndex * pageSize);
//         // log.info("params: {}", params);
//         List<EntityChnDetectCont> entities = chnMapper.chnDetectContSelect(params);
//         // log.info("entities: {}", entities);
//         return entities;
//     }

//     @Override
//     public List<EntityChnDetectCont> chnDetectContSelectByYearSno(String cprsYr, String crtrYr, String chnDtctSno, String chnDtctObjtId, Integer pageIndex, Integer pageSize) {
//         String chnDtctId = chnMapper.getChnDtctId(null, cprsYr, crtrYr, chnDtctSno);
//         if (chnDtctId == null) {
//             return new ArrayList<>();
//         }
//         return chnDetectContSelectByUuidIncludePnu(chnDtctId, chnDtctObjtId, pageIndex, pageSize);
//     }

// >>>>>>> 9863f00 (사용안하는 매퍼 삭제)
    // ====================================================================================================


    @Override
    public List<EntityChnDetectCont> chnDetectContSelectByUuidIncludePnu(String chnDtctId, String chnDtctObjtId, Integer pageIndex, Integer pageSize) {
        String chnDtctMstId = chnMapper.getChnDtctMstId(chnDtctId, null, null, null);
        // return chnDetectContSelect(chnDtctMstId, pageIndex, pageSize);
        pageIndex = pageIndex != null ? pageIndex : 0;
        pageSize  = pageSize  != null ? pageSize  : 10;
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        params.put("chnDtctObjtId", chnDtctObjtId);
        params.put("limit", pageSize);
        params.put("offset", pageIndex * pageSize);
        // log.info("params: {}", params);
        List<EntityChnDetectCont> entities = chnMapper.chnDetectContSelectIncludePnu(params);
        // log.info("entities: {}", entities);
        return entities;
    }

    // ====================================================================================================
    // ====================================================================================================

}
