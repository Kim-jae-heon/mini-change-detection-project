package com.innopam.kcd.cdi.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.innopam.kcd.cdi.config.ChnDetectConfig;
import com.innopam.kcd.cdi.dto.DtoLrmMast;
import com.innopam.kcd.cdi.entity.EntityLrmCont;
import com.innopam.kcd.cdi.entity.EntityLrmMast;
import com.innopam.kcd.cdi.mapper.oracle_lrm.LrmOracleMapper;
import com.innopam.kcd.cdi.mapper.postgres.LrmMapper;
import com.innopam.kcd.cdi.mapper.postgres.PostgresMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class LrmServiceImpl implements LrmService {

    // ====================================================================================================
    // ====================================================================================================

    private final PostgresMapper postgresMapper;
    private final LrmMapper lrmPostgresMapper;
    private final ChnDetectConfig chnDetectConfig;

    // ====================================================================================================
    // ====================================================================================================

    void lrmContPartitionCheckAndCreate(String lrmSyncYmd, boolean createIfNotExists) {
        String partitionTableName = chnDetectConfig.tableNameLrmCont + "_" + lrmSyncYmd;
        List<String> partitions = postgresMapper.selectPartitionNamesOfTableName(chnDetectConfig.tableNameLrmCont);
        boolean partitionExists = 0 <= partitions.indexOf(partitionTableName);
        if (!partitionExists && createIfNotExists) {
            lrmPostgresMapper.lrmContPartitionCreate(lrmSyncYmd);
            log.info("Created partition table: " + partitionTableName);
        } else {
            log.info("Partition table already exists: " + partitionTableName);
        }
    }

    // ====================================================================================================
    // ====================================================================================================

    @Override
    public List<EntityLrmMast> lrmMastSelect(Map<String, Object> params) {
        List<EntityLrmMast> entities = lrmPostgresMapper.lrmMastSelect(params);
        return entities;
    }

    // ====================================================================================================

    @Override
    public EntityLrmMast lrmMastGet(String lrmSyncYmd) {
        if (lrmSyncYmd == null || lrmSyncYmd.isEmpty()) {
            return null;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("lrmSyncYmd", lrmSyncYmd);
        List<EntityLrmMast> entities = lrmMastSelect(params);
        if (0 < entities.size()) {
            return entities.get(0);
        }
        return null;
    }

    // ====================================================================================================

    @Override
    public EntityLrmMast lrmMastUpsert(DtoLrmMast dtoRequest) {
        EntityLrmMast entity = DtoLrmMast.toEntity(dtoRequest);
        if (entity.getCnt() == null || entity.getCnt().trim().isEmpty()) {
            entity.setCnt(null);
        }
        lrmContPartitionCheckAndCreate(entity.getLrmSyncYmd(), true);
        lrmPostgresMapper.lrmMastUpsert(entity);
        entity = lrmMastGet(entity.getLrmSyncYmd());
        return entity;
    }

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================
    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================


    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================
    // ====================================================================================================

    @Override
    public void lrmContSyncFromAsync(String lrmSyncYmd) {
        java.util.concurrent.CompletableFuture.runAsync(() -> {
            String targetYmd = lrmSyncYmd;
            try {
                // 최신 마스터 정보 조회 후 상태가 ERROR인지 확인
                Map<String, Object> latestParams = new HashMap<>();
                latestParams.put("limit", 1);
                List<EntityLrmMast> latestMasters = lrmPostgresMapper.lrmMastSelect(latestParams);
                if (latestMasters != null && !latestMasters.isEmpty()) {
                    EntityLrmMast latestMaster = latestMasters.get(0);
                    if ("ERROR".equals(latestMaster.getSyncStatus())) {
                        targetYmd = latestMaster.getLrmSyncYmd();
                        log.info("Latest master status is ERROR in Async. Overriding {} with {}", lrmSyncYmd, targetYmd);
                    }
                }

                // Update status to RUNNING
                EntityLrmMast lrmMast = lrmMastGet(targetYmd);
                if (lrmMast == null) {
                    DtoLrmMast dtoLrmMast = DtoLrmMast.builder()
                        .lrmSyncYmd(targetYmd)
                        .syncStatus("RUNNING")
                        .build();
                    lrmMast = lrmMastUpsert(dtoLrmMast);
                } else {
                    lrmMast.setSyncStatus("RUNNING");
                    lrmPostgresMapper.lrmMastUpdate(lrmMast);
                }

                lrmContSyncFrom(targetYmd);

                // Update status to DONE
                lrmMast = lrmMastGet(targetYmd);
                if (lrmMast != null) {
                    lrmMast.setSyncStatus("DONE");
                    lrmMast.setSyncedCnt(lrmMast.getTotalCnt());
                    lrmMast.setEstEndDt(null);
                    lrmPostgresMapper.lrmMastUpdate(lrmMast);
                }
            } catch (Exception e) {
                log.error("Error in lrmContSyncFromAsync: " + e.getMessage(), e);
                EntityLrmMast lrmMast = lrmMastGet(targetYmd);
                if (lrmMast != null) {
                    lrmMast.setSyncStatus("ERROR");
                    lrmMast.setEstEndDt(null);
                    lrmPostgresMapper.lrmMastUpdate(lrmMast);
                }
            }
        });
    }

    @Override
    public int lrmContSyncFrom(String lrmSyncYmd) {
        log.info("lrmContSyncFrom {} started", lrmSyncYmd);

        String targetYmd = lrmSyncYmd;
        // 최신 마스터 정보 조회 후 상태가 ERROR인지 확인
        Map<String, Object> latestParams = new HashMap<>();
        latestParams.put("limit", 1);
        List<EntityLrmMast> latestMasters = lrmPostgresMapper.lrmMastSelect(latestParams);
        if (latestMasters != null && !latestMasters.isEmpty()) {
            EntityLrmMast latestMaster = latestMasters.get(0);
            if ("ERROR".equals(latestMaster.getSyncStatus())) {
                targetYmd = latestMaster.getLrmSyncYmd();
                log.info("Latest master status is ERROR. Overriding {} with {}", lrmSyncYmd, targetYmd);
            }
        }

        EntityLrmMast lrmMast = lrmMastGet(targetYmd);
        if (lrmMast == null) {
            DtoLrmMast dtoLrmMast = DtoLrmMast.builder()
                .lrmSyncYmd(targetYmd)
                .build();
            lrmMast = lrmMastUpsert(dtoLrmMast);
        }
        int count = 0;
        boolean useSelectPnu = true;
        if (useSelectPnu) {
            List<String> pgPnuList = lrmPostgresMapper.lrmContSelectPnu(targetYmd);
            List<String> oraclePnuList = lrmOracleMapper.lrmContSelectPnu(new HashMap<>());

            if (pgPnuList != null && !pgPnuList.isEmpty() && oraclePnuList != null && !oraclePnuList.isEmpty()) {
                log.info("lrmContSyncFrom - excluding {} already synced PNUs from {} Oracle items.", pgPnuList.size(), oraclePnuList.size());

                // removeAll의 성능 문제를 해결하기 위해 HashSet 사용
                java.util.Set<String> pgPnuSet = new java.util.HashSet<>(pgPnuList);
                // 4,000만 건 대용량 처리를 위해 필터링 리스트의 초기 용량을 설정하여 속도 향상
                java.util.List<String> filteredList = new java.util.ArrayList<>(oraclePnuList.size());

                int total = oraclePnuList.size();
                int logStep = Math.max(1, total / 100); // 1% 마다 로그 출력

                for (int i = 0; i < total; i++) {
                    String pnu = oraclePnuList.get(i);
                    if (!pgPnuSet.contains(pnu)) {
                        filteredList.add(pnu);
                    }

                    if ((i + 1) % logStep == 0 || (i + 1) == total) {
                        log.info("lrmContSyncFrom - exclusion progress: {}/{} ({}%)", (i + 1), total, (int)((double)(i + 1) / total * 100));
                    }
                }
                oraclePnuList = filteredList;
                log.info("lrmContSyncFrom - exclusion completed. Target sync items: {}", oraclePnuList.size());
            }

            // total_cnt 설정
            lrmMast.setTotalCnt(Integer.toString(oraclePnuList.size()));
            lrmMast.setSyncedCnt("0");
            lrmPostgresMapper.lrmMastUpdate(lrmMast);

            count = lrmContSyncFromBySelectPnu(targetYmd, oraclePnuList, 1000);
            count += (pgPnuList != null) ? pgPnuList.size() : 0;
        } else {
            List<EntityLrmCont> entities = ngnpLrmContSelect(new HashMap<>());
            count = lrmContSyncFromBySelectEntity(targetYmd, entities, 2000);
        }
        log.info("lrmContSyncFrom {} completed : {}", targetYmd, count);
        lrmMast.setCnt(Integer.toString(count));
        lrmPostgresMapper.lrmMastUpdate(lrmMast);
        return count;
    }

    // ====================================================================================================

    int lrmContSyncFromBySelectEntity(String lrmSyncYmd, List<EntityLrmCont> entities, int batchSize) {
        log.info("lrmContSyncFrom {} started, entities size: {}", lrmSyncYmd, entities.size());
        int count = 0;
        boolean batch = 1 < batchSize;
        if (batch) {
            for (int i = 0; i < entities.size(); i += batchSize) {
                List<EntityLrmCont> list = entities.subList(i, Math.min(i + batchSize, entities.size()));
                for (EntityLrmCont entity : list) {
                    entity.setLrmSyncYmd(lrmSyncYmd);
                }
                lrmPostgresMapper.lrmContInsertList(list);
                count += list.size();
                log.info("lrmContSyncFrom - batch insert: {} records inserted.", count);
            }
        } else {
            for (EntityLrmCont entity : entities) {
                entity.setLrmSyncYmd(lrmSyncYmd);
                lrmPostgresMapper.lrmContInsert(entity);
                count++;
                if (count % 1000 == 0) {
                    log.info("lrmContSyncFrom - insert progress: {} records inserted.", count);
                }
            }
        }
        log.info("lrmContSyncFrom {} inserted: {}", lrmSyncYmd, count);
        return count;
    }

    int lrmContSyncFromBySelectPnu(String lrmSyncYmd, List<String> pnuList, int batchSize) {
        log.info("lrmContSyncFromBySelect {} started, pnuList size {}", lrmSyncYmd, pnuList.size());
        int count = 0;
        int totalSize = pnuList.size();
        long startTime = System.currentTimeMillis();
        int progressInterval = 10000;
        boolean batch = 1 < batchSize;
        if (batch) {
            for (int i = 0; i < totalSize; i += batchSize) {
                List<String> pnuSubList = pnuList.subList(i, Math.min(i + batchSize, totalSize));
                List<EntityLrmCont> list = lrmOracleMapper.lrmContSelectByPnuList(pnuSubList);
                if (0 < list.size()) {
                    for (EntityLrmCont entity : list) {
                        entity.setLrmSyncYmd(lrmSyncYmd);
                    }
                    lrmPostgresMapper.lrmContInsertList(list);
                    count += list.size();
                    log.info("lrmContSyncFromBySelectPnu - batch insert: {} records inserted.", count);
                }
                if (count % progressInterval < batchSize) {
                    updateSyncProgress(lrmSyncYmd, count, totalSize, startTime);
                }
            }
        } else {
            for (String pnu : pnuList) {
                EntityLrmCont entity = ngnpLrmContGet(pnu);
                entity.setLrmSyncYmd(lrmSyncYmd);
                lrmPostgresMapper.lrmContInsert(entity);
                count++;
                if (count % 1000 == 0) {
                    log.info("lrmContSyncFromBySelectPnu - insert progress: {} records inserted.", count);
                }
                if (count % progressInterval == 0) {
                    updateSyncProgress(lrmSyncYmd, count, totalSize, startTime);
                }
            }
        }
        log.info("lrmContSyncFromBySelectPnu {} processed: {}", lrmSyncYmd, count);
        return count;
    }

    // ====================================================================================================

// <<<<<<< HEAD
// =======
    void updateSyncProgress(String lrmSyncYmd, int count, int totalSize, long startTime) {
        long elapsed = System.currentTimeMillis() - startTime;
        long etaMs = (count > 0) ? (elapsed * (totalSize - count) / count) : 0;
        java.sql.Timestamp estEndDt = new java.sql.Timestamp(System.currentTimeMillis() + etaMs);

        EntityLrmMast mast = lrmMastGet(lrmSyncYmd);
        if (mast != null) {
            mast.setSyncedCnt(Integer.toString(count));
            mast.setEstEndDt(estEndDt.toString());
            lrmPostgresMapper.lrmMastUpdate(mast);
        }

        log.info("lrmContSyncFromBySelectPnu - progress: {}/{} ({}%), elapsed: {}s, ETA: {}s",
            count, totalSize,
            (int)((double) count / totalSize * 100),
            elapsed / 1000, etaMs / 1000);
    }

//     // ====================================================================================================

//     @Override
//     public int lrmContSyncInto(String lrmSyncYmd) {
//         int count = 0;
//         // boolean useSelectPnu = true;
//         // if (useSelectPnu) {
//         //    List<String> pnuList = lrmPostgresMapper.lrmContSelectPnu(lrmSyncYmd);
//         //    return lrmContSyncIntoBySelectPnu(lrmSyncYmd, pnuList, 1000);
//         // }
//         return count;
//     }

//     int lrmContSyncIntoBySelectPnu(String lrmSyncYmd, List<String> pnuList, int batchSize) {
//         // log.info("lrmContSyncIntoBySelect {} started, pnuList size {}", lrmSyncYmd, pnuList.size());
//         int count = 0;
//         // boolean batch = 1 < batchSize;
//         // if (batch) {
//         //    for (int i = 0; i < pnuList.size(); i += batchSize) {
//         //        List<String> pnuSubList = pnuList.subList(i, Math.min(i + batchSize, pnuList.size()));
//         //        Map<String, Object> params = new HashMap<>();
//         //        params.put("lrmSyncYmd", lrmSyncYmd);
//         //        params.put("pnuList", pnuSubList);
//         //        List<EntityLrmCont> list = lrmPostgresMapper.lrmContSelectByPnuList(params);
//         //        if (0 < list.size()) {
//         //            lrmOracleMapper.lrmContInsertList(list);
//         //            count += list.size();
//         //            log.info("lrmContSyncIntoBySelectPnu - batch insert: {} records inserted.", count);
//         //        }
//         //    }
//         // } else {
//         //    for (String pnu : pnuList) {
//         //        EntityLrmCont entity = ngnpLrmContGet(pnu);
//         //        lrmOracleMapper.lrmContInsert(entity);
//         //        count++;
//         //        if (count % 1000 == 0) {
//         //            log.info("lrmContSyncIntoBySelectPnu - insert progress: {} records inserted.", count);
//         //        }
//         //    }
//         // }
//         // log.info("lrmContSyncIntoBySelectPnu {} processed: {}", lrmSyncYmd, count);
//         return count;

//     }

// >>>>>>> a53f3f4 (LRM 동기화 진행률 추적 기능 구현: 총 건수, 완료 건수, 예상 완료 시간 필드 추가 및 관련 로직 수정)
    // ====================================================================================================
    // ====================================================================================================

    private final LrmOracleMapper lrmOracleMapper;

    // ====================================================================================================

    // ====================================================================================================

    @Override
    public List<EntityLrmCont> ngnpLrmContSelect(Map<String, Object> params) {
        List<EntityLrmCont> entities = lrmOracleMapper.lrmContSelect(params);
        return entities;
    }

    // ====================================================================================================

    // ====================================================================================================

    @Override
    public List<EntityLrmCont> ngnpLrmContSelect(String pnu) {
        Map<String, Object> params = new HashMap<>();
        params.put("pnu", pnu);
        params.put("limit", 100);
        params.put("offset", 0);
        List<EntityLrmCont> entities = lrmOracleMapper.lrmContSelect(params);
        return entities;
    }

    @Override
    public EntityLrmCont ngnpLrmContGet(String pnu) {
        List<EntityLrmCont> entities = ngnpLrmContSelect(pnu);
        if (0 < entities.size()) {
            return entities.get(0);
        }
        return null;
    }

    // ====================================================================================================

    // ====================================================================================================

    // ====================================================================================================


    // ====================================================================================================

    // ====================================================================================================

    // @Override
    // public int ngnpLrmContRemove() {
    //    // int ret = lrmOracleMapper.lrmContRemove();
    //    // return ret;
    //    return 0;
    // }

    // ====================================================================================================

    @Override
    public EntityLrmCont lrmPnuSelectByCoordinate(double lon, double lat) {
        Map<String, Object> params = new HashMap<>();
        params.put("lon", lon);
        params.put("lat", lat);
        return lrmPostgresMapper.lrmPnuSelectByCoordinate(params);
    }

    // ====================================================================================================
    // ====================================================================================================

}
