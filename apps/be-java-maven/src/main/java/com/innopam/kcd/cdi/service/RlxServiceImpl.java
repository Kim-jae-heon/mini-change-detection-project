package com.innopam.kcd.cdi.service;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.geotools.api.feature.simple.SimpleFeature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.nio.charset.Charset;
import org.geotools.api.data.Transaction;
import org.geotools.api.data.FeatureWriter;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.ShapefileDataStoreFactory;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.io.WKTReader;
import com.innopam.kcd.cdi.entity.EntityChnDetectCode;

import com.innopam.kcd.cdi.config.ChnDetectConfig;
import com.innopam.kcd.cdi.config.CdiApiCode;
import com.innopam.kcd.cdi.entity.EntityChnDetectMast;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectList;
import com.innopam.kcd.cdi.entity.EntityRlbChnDetectTotal;
import com.innopam.kcd.cdi.exception.CdiException;
import com.innopam.kcd.cdi.mapper.oracle.NgnpMapper;
import com.innopam.kcd.cdi.mapper.postgres.ChnMapper;
import com.innopam.kcd.cdi.mapper.postgres.RlxMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class RlxServiceImpl implements RlxService {

    private final ChnDetectConfig chnDetectConfig;
    private final RlxMapper rlxMapper;
    private final ChnMapper chnMapper;
    private final NgnpMapper ngnpMapper;
    private final RlxTransactionService rlxTransactionService;

    // BATCH ExecutorType 으로 chnRlbChnDetectListSyncInto 의 row-by-row INSERT 를 일괄 전송하기 위해 직접 주입.
    // Lombok @RequiredArgsConstructor + @Qualifier 가 함께 동작하지 않아 field injection 사용.
    @Autowired
    @Qualifier("oracleSqlSessionFactory")
    private SqlSessionFactory oracleSqlSessionFactory;

    // ====================================================================================================
    // ====================================================================================================

    // ====================================================================================================

    @Override
    public int chnRlaLdgrBasSyncFrom() {
        String pnuSyncYmd = LocalDate.now().toString().replaceAll("-", "");
        log.info("[{}] chnRlaLdgrBasSyncFrom - started.", pnuSyncYmd);
        int count = rlxTransactionService.chnRlaLdgrBasSyncFrom(
            pnuSyncYmd,
            2000
        );

        // 적재(DELETE+INSERT) 직후 통계 갱신. autovacuum 보다 먼저 fill 이 시작되면
        // 오늘 회차가 없던 통계로 실행계획이 세워져 비정상적으로 느려질 수 있다. 수 초 소요.
        rlxMapper.rlaLdgrBasContAnalyze();
        log.info("[{}] chnRlaLdgrBasSyncFrom - analyze completed.", pnuSyncYmd);

        int filledMpqdCount = rlaLdgrBasContFillMpqdNoFromShape(pnuSyncYmd, 10000);
        log.info("[{}] chnRlaLdgrBasSyncFrom - mpqd_no filled by shape (total): {}", pnuSyncYmd, filledMpqdCount);
        int ntnwCount = rlxMapper.ntnwMpqdSyncFromLdgr();
        log.info("[{}] chnRlaLdgrBasSyncFrom - completed. inserted count: {}, ntnw update count: {}", pnuSyncYmd, count, ntnwCount);
        return count;
    }

    /**
     * mpqd_no 가 NULL 인 대장에 도엽번호를 공간 조인으로 채운다.
     * 2026-10-01 부터 SQL 이 단일 패스(한 번 호출로 매칭 가능한 행 전부 갱신)이므로 보통 2회 호출로 끝난다.
     * (1회차: 전부 갱신, 2회차: 0 반환 → 종료). batchSize 는 SQL 에서 더 이상 쓰지 않고 루프 종료 판단에만 쓴다.
     */
    @Override
    public int rlaLdgrBasContFillMpqdNoFromShape(String pnuSyncYmd, int batchSize) {
        log.info("[{}] rlaLdgrBasContFillMpqdNoFromShape - started. batchSize: {}", pnuSyncYmd, batchSize);
        final int MAX_ITER = 10000; // 안전 가드: 어떤 비정상 상황에서도 무한 루프 방지
        int total = 0;
        int iter = 0;
        while (true) {
            Map<String, Object> params = new HashMap<>();
            params.put("pnuSyncYmd", pnuSyncYmd);
            params.put("batchSize", batchSize);
            int updated = rlxMapper.rlaLdgrBasContFillMpqdNoFromShape(params);
            total += updated;
            iter++;
            log.info("[{}] rlaLdgrBasContFillMpqdNoFromShape - iter: {}, updated: {}, total: {}", pnuSyncYmd, iter, updated, total);
            if (updated == 0) break;
            if (updated < batchSize) break; // 마지막 batch 면 다음 iter 의 0 결과를 기다리지 않고 즉시 종료
            if (iter >= MAX_ITER) {
                log.warn("[{}] rlaLdgrBasContFillMpqdNoFromShape - max iteration guard triggered. iter: {}, total: {}", pnuSyncYmd, iter, total);
                break;
            }
        }
        log.info("[{}] rlaLdgrBasContFillMpqdNoFromShape - completed. total: {}", pnuSyncYmd, total);
        return total;
    }

    // ====================================================================================================
    // ====================================================================================================


    // ====================================================================================================

    private List<EntityChnDetectCode> chnDetectClsCdCache = null;

    String getClsName(String codeStr) {
        if (codeStr == null) return null;
        if (chnDetectClsCdCache == null) {
            Map<String, Object> params = new HashMap<>();
            params.put("cls", "ChnDetectClsCd");
            chnDetectClsCdCache = chnMapper.chnDetectCodeSelect(params);
        }
        for (EntityChnDetectCode c : chnDetectClsCdCache) {
            if (c.getCode().equals(codeStr)) {
                // Return codeId as per input matching logic
                return c.getCodeId() != null ? c.getCodeId() : c.getCodeNm();
            }
        }
        return codeStr; // fallback
    }

    @Override
    public boolean chnRlbShpFileCopyToGeoserver(String chnDtctId, String reqEpno, String reqIp) {
        String chnDtctMstId = chnMapper.getChnDtctMstId(chnDtctId, null, null, null);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> list = chnMapper.chnDetectMastSelect(params);
        if (list.isEmpty()) return false;
        EntityChnDetectMast chnDetectMast = list.get(0);
        String cprsYr = chnDetectMast.getCprsYr();
        String crtrYr = chnDetectMast.getCrtrYr();

        File destFile = new File(
            chnDetectConfig.getSysGeoServerChnDetectLayersRoot(),
            String.format("aicd-%s-%s-total.shp", cprsYr, crtrYr)
        );
        log.info("[SHP] Starting shapefile generation: {}", destFile.getAbsolutePath());

        ShapefileDataStore dataStore = null;
        FeatureWriter<SimpleFeatureType, SimpleFeature> writer = null;
        try {
            Integer srid = rlxMapper.rlbChnDetectListSridSelect(params);
            if (srid == null) srid = 5186;

            SimpleFeatureTypeBuilder typeBuilder = new SimpleFeatureTypeBuilder();
            typeBuilder.setName("Location");
            typeBuilder.setSRS("EPSG:" + srid);
            typeBuilder.add("the_geom", MultiPolygon.class);
            typeBuilder.length(40).add("uid", String.class);
            typeBuilder.length(10).add("map_id", String.class);
            typeBuilder.length(4).add("before_yr", Integer.class);
            typeBuilder.length(4).add("after_yr", Integer.class);
            typeBuilder.length(6).userData("decimalCount", 2).add("cd_prob", Double.class);
            typeBuilder.length(20).add("before_c", String.class);
            typeBuilder.length(6).userData("decimalCount", 2).add("before_p", Double.class);
            typeBuilder.length(20).add("after_c", String.class);
            typeBuilder.length(6).userData("decimalCount", 2).add("after_p", Double.class);
            final SimpleFeatureType TYPE = typeBuilder.buildFeatureType();

            // 1. 대용량 처리를 위한 최적화 파라미터 구성
            ShapefileDataStoreFactory dataStoreFactory = new ShapefileDataStoreFactory();
            Map<String, Serializable> dsParams = new HashMap<>();
            dsParams.put("url", destFile.toURI().toURL());
            dsParams.put("memory mapped buffer", Boolean.FALSE); // 2GB NIO 제한 해제 (핵심)
            dsParams.put("enable fid index", Boolean.FALSE);    // 쓰기 시 부하 방지
            dsParams.put("create spatial index", Boolean.TRUE); // 공간 인덱스 활성화 (AUTO_COMMIT 사용 시 OOM 방지 가능)

            // 이어쓰기 방지: 기존 파일 및 관련 컴포넌트들(.shx, .dbf, .prj) 모두 삭제
            if (destFile.exists()) {
                log.info("[SHP] Existing file found. Overwriting (deleting original first): {}", destFile.getAbsolutePath());
                String baseName = destFile.getAbsolutePath().substring(0, destFile.getAbsolutePath().lastIndexOf("."));
                String[] exts = { ".shp", ".shx", ".dbf", ".prj", ".qix", ".fix", ".sbn", ".sbx" };
                for (String ext : exts) {
                    File f = new File(baseName + ext);
                    if (f.exists()) f.delete();
                }
            }
            
            dataStore = (ShapefileDataStore) dataStoreFactory.createNewDataStore(dsParams);
            dataStore.createSchema(TYPE);
            dataStore.setCharset(Charset.forName("UTF-8"));

            // 2. Transaction.AUTO_COMMIT 사용 → DiffTransactionState 로직 완전 제거
            //    commit() 호출 시 readFileToByteArray 호출이 발생하지 않음 → 2GB OOM 해결
            writer = dataStore.getFeatureWriterAppend(dataStore.getTypeNames()[0], Transaction.AUTO_COMMIT);

            WKTReader reader = new WKTReader();
            int limit = 5000;
            long totalProcessed = 0;

            // 도엽(mpqd) 목록 조회
            Map<String, Object> mpqdQueryParams = new HashMap<>();
            mpqdQueryParams.put("cprsYr", cprsYr);
            mpqdQueryParams.put("crtrYr", crtrYr);
            List<Map<String, Object>> mpqdList = rlxMapper.selectChnDtctMpqdListForShp(mpqdQueryParams);

            if (mpqdList != null) {
                log.info("[SHP] mpqd count: {}", mpqdList.size());
                for (Map<String, Object> mpqdData : mpqdList) {
                    String mpqdNo = (String) mpqdData.get("mpqdNo");
                    String mstId = String.valueOf(mpqdData.get("chnDtctMstId"));

                    int offset = 0;
                    while (true) {
                        Map<String, Object> partParams = new HashMap<>();
                        partParams.put("chnDtctMstId", mstId);
                        partParams.put("mpqdNo", mpqdNo);
                        partParams.put("limit", limit);
                        partParams.put("offset", offset);

                        List<EntityRlbChnDetectList> features = rlxMapper.selectChnDtctContPartitionByMpqdForShp(partParams);
                        if (features == null || features.isEmpty()) break;

                        for (EntityRlbChnDetectList entity : features) {
                            if (entity.getChnDtctPolygon() == null) continue;
                            try {
                                SimpleFeature feature = writer.next();
                                feature.setAttribute("the_geom", reader.read(entity.getChnDtctPolygon()));
                                feature.setAttribute("uid",       entity.getChnDtctObjtId());
                                feature.setAttribute("map_id",    entity.getMpqdNo());
                                feature.setAttribute("before_yr", formatInt(entity.getCprsYr()));
                                feature.setAttribute("after_yr",  formatInt(entity.getCrtrYr()));
                                feature.setAttribute("cd_prob",   formatDecimal(entity.getChnDtctProb(), 2));
                                feature.setAttribute("before_c",  getClsName(entity.getBfClsCd()));
                                feature.setAttribute("before_p",  formatDecimal(entity.getBfClsProb(), 2));
                                feature.setAttribute("after_c",   getClsName(entity.getAfClsCd()));
                                feature.setAttribute("after_p",   formatDecimal(entity.getAfClsProb(), 2));
                                writer.write();
                            } catch (Exception e) {
                                log.error("[SHP] Feature error: {}", e.getMessage());
                            }
                        }
                        totalProcessed += features.size();
                        offset += limit;
                    }
                    log.info("[SHP] Writing... total processed: {} records (after mpqd {})", totalProcessed, mpqdNo);
                }
            }

            log.info("[SHP] Completed. total: {} records", totalProcessed);
            return true;
        } catch (Exception e) {
            log.error("[SHP] Failed: {}", e.getMessage(), e);
            return false;
        } finally {
            // 3. 자원 해제 (역순) - 파일 락 방지
            if (writer != null) { try { writer.close(); } catch (Exception e) { log.error("[SHP] Writer close error: {}", e.getMessage()); } }
            if (dataStore != null) { dataStore.dispose(); }
        }
    }

    @Override
    public boolean chnRlbShpFileCopyToGeoserverFromKamco(String chnDtctId, String reqEpno, String reqIp) {
        String chnDtctMstId = chnMapper.getChnDtctMstId(chnDtctId, null, null, null);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> list = chnMapper.chnDetectMastSelect(params);
        if (list.isEmpty()) return false;
        EntityChnDetectMast chnDetectMast = list.get(0);
        String cprsYr = chnDetectMast.getCprsYr();
        String crtrYr = chnDetectMast.getCrtrYr();

        File destFile = new File(
            chnDetectConfig.getSysGeoServerChnDetectLayersRoot(),
            String.format("aicd-%s-%s.shp", cprsYr, crtrYr)
        );
        log.info("[SHP-DTCT] Starting shapefile generation from PG (TB_RLB_CHN_DTCT_LST): {}", destFile.getAbsolutePath());

        ShapefileDataStore dataStore = null;
        FeatureWriter<SimpleFeatureType, SimpleFeature> writer = null;
        try {
            Integer srid = rlxMapper.rlbChnDetectListSridSelect(params);
            if (srid == null) srid = 5186;

            SimpleFeatureTypeBuilder typeBuilder = new SimpleFeatureTypeBuilder();
            typeBuilder.setName("Location");
            typeBuilder.setSRS("EPSG:" + srid);
            typeBuilder.add("the_geom", MultiPolygon.class);
            typeBuilder.length(40).add("uid", String.class);
            final SimpleFeatureType TYPE = typeBuilder.buildFeatureType();

            ShapefileDataStoreFactory dataStoreFactory = new ShapefileDataStoreFactory();
            Map<String, Serializable> dsParams = new HashMap<>();
            dsParams.put("url", destFile.toURI().toURL());
            dsParams.put("memory mapped buffer", Boolean.FALSE);
            dsParams.put("enable fid index", Boolean.TRUE);
            dsParams.put("create spatial index", Boolean.TRUE);

            if (destFile.exists()) {
                log.info("[SHP-DTCT] Overwriting existing file: {}", destFile.getAbsolutePath());
                String baseName = destFile.getAbsolutePath().substring(0, destFile.getAbsolutePath().lastIndexOf("."));
                String[] exts = { ".shp", ".shx", ".dbf", ".prj", ".qix", ".fix", ".sbn", ".sbx" };
                for (String ext : exts) {
                    File f = new File(baseName + ext);
                    if (f.exists()) f.delete();
                }
            }
            
            dataStore = (ShapefileDataStore) dataStoreFactory.createNewDataStore(dsParams);
            dataStore.createSchema(TYPE);
            dataStore.setCharset(Charset.forName("UTF-8"));

            writer = dataStore.getFeatureWriterAppend(dataStore.getTypeNames()[0], Transaction.AUTO_COMMIT);

            WKTReader reader = new WKTReader();
            int limit = 5000;
            int offset = 0;
            long totalProcessed = 0;

            while (true) {
                Map<String, Object> queryParams = new HashMap<>();
                queryParams.put("chnDtctMstId", chnDtctMstId);
                queryParams.put("limit", limit);
                queryParams.put("offset", offset);

                List<EntityRlbChnDetectList> features = rlxMapper.selectChnDtctContForShp(queryParams);
                if (features == null || features.isEmpty()) break;

                for (EntityRlbChnDetectList entity : features) {
                    try {
                        if (entity.getChnDtctPolygon() == null) continue;   
                        SimpleFeature feature = writer.next();
                        feature.setAttribute("the_geom", reader.read(entity.getChnDtctPolygon()));
                        feature.setAttribute("uid",       entity.getChnDtctObjtId());
                        writer.write();
                        totalProcessed++;
                    } catch (Exception e) {
                        log.error("[SHP-DTCT] Feature error (uid: {}): {}", entity.getChnDtctObjtId(), e.getMessage());
                    }
                }
                offset += limit;
                log.info("[SHP-DTCT] Writing... current success count: {} records", totalProcessed);
            }

            log.info("[SHP-DTCT] Completed. total success: {} records", totalProcessed);
            return true;
        } catch (Exception e) {
            log.error("[SHP-DTCT] Failed: {}", e.getMessage(), e);
            return false;
        } finally {
            if (writer != null) { try { writer.close(); } catch (Exception e) {} }
            if (dataStore != null) { dataStore.dispose(); }
        }
    }


    Double formatDecimal(String val, int scale) {
        if (val == null) return null;
        try {
            double d = Double.parseDouble(val);
            double factor = Math.pow(10, scale);
            return Math.round(d * factor) / factor;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    Integer formatInt(String val) {
        if (val == null) return null;
        try {
            return (int) Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ====================================================================================================


    // ====================================================================================================

    /**
     * 국유재산정보와 PNU변화탐지매핑결과를 조인하여 국유재산변화정보를 생성
     */
    @Override
    public int chnRlbChnDetectListBuild(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListBuild() started [{}]", pnuSyncYmd, chnDtctMstId);
        rlxMapper.rlbChnDetectListRemove(pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("chnDtctMstId", chnDtctMstId);
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());
        int ret = rlxMapper.rlbChnDetectListBuild(params);
        log.info("[{}] chnRlbChnDetectListBuild() completed : {}", pnuSyncYmd, ret);
        return ret;
    }

    // ====================================================================================================

    // ====================================================================================================

    @Override
    public int chnRlbChnDetectListSyncInto(String pnuSyncYmd, String chnDtctMstId) {
        log.info("[{}] chnRlbChnDetectListSyncInto started. id: {}", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("pnuSyncYmd", pnuSyncYmd);
        if (chnDtctMstId != null) {
            params.put("chnDtctMstId", chnDtctMstId);
        }
        List<EntityRlbChnDetectList> entities = rlxMapper.rlbChnDetectListSelect(params);

        // ExecutorType.BATCH 로 INSERT 들을 일괄 전송하여 네트워크 round-trip 을 대폭 줄임.
        // FLUSH_INTERVAL row 마다 flush + commit 으로 UNDO/redo 부담 분산.
        final int FLUSH_INTERVAL = 1000;
        final int LOG_INTERVAL = 2000;
        int count = 0;
        try (SqlSession batchSession = oracleSqlSessionFactory.openSession(ExecutorType.BATCH, false)) {
            NgnpMapper batchMapper = batchSession.getMapper(NgnpMapper.class);
            for (EntityRlbChnDetectList entity : entities) {
                batchMapper.rlbChnDetectListInsert(entity);
                count++;
                if (count % FLUSH_INTERVAL == 0) {
                    batchSession.flushStatements();
                    batchSession.commit();
                    batchSession.clearCache();
                }
                if (count % LOG_INTERVAL == 0) {
                    log.info("[{}] rlbChnDetectListSync inserted count: {}", pnuSyncYmd, count);
                }
            }
            batchSession.flushStatements();
            batchSession.commit();
        }
        log.info("[{}] chnRlbChnDetectListSyncInto completed. total: {}", pnuSyncYmd, count);
        return count;
    }

    // ====================================================================================================

    @Override
    public int chnRlbChnDetectListBuildNoChangeInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListBuildNoChangeInOracle() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            log.info("[{}] rlbChnDetectListBuildNoChangeInOracle() completed : {}", pnuSyncYmd, 0);
            return 0;
        }
        EntityChnDetectMast entity = entities.get(0);
        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("chnCd", "0");
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());
        params.put("limit", 10000);

        int totalRet = 0;
        while (true) {
            int ret = ngnpMapper.rlbChnDetectListBuildNoChange(params);
            log.info("[{}] rlbChnDetectListBuildNoChangeInOracle() ret : {}", pnuSyncYmd, ret);
            totalRet += ret;
            if (ret < 10000) break;
        }

        log.info("[{}] rlbChnDetectListBuildNoChangeInOracle() completed : {}", pnuSyncYmd, totalRet);
        return totalRet;
    }

    @Override
    public int chnRlbChnDetectListBuildExcludedAreaInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInOracle() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInOracle() completed : {}", pnuSyncYmd, 0);
            return 0;
        }

        List<String> excludedMpqdNos = chnMapper.getExcludedMpqdNos(chnDtctMstId);
        if (excludedMpqdNos.isEmpty()) {
            log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInOracle() completed : {}", pnuSyncYmd, 0);
            return 0;
        }

        EntityChnDetectMast entity = entities.get(0);
        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("chnCd", "3");
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());

        int totalRet = 0;
        int batchSize = 500;
        for (int i = 0; i < excludedMpqdNos.size(); i += batchSize) {
            int end = Math.min(i + batchSize, excludedMpqdNos.size());
            params.put("mpqdNos", excludedMpqdNos.subList(i, end));
            int ret = ngnpMapper.rlbChnDetectListBuildExcludedArea(params);
            log.info("rlbChnDetectListBuildExcludedArea() ret : {}", ret);
            totalRet += ret;
        }

        log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInOracle() completed : {}", pnuSyncYmd, totalRet);
        return totalRet;
    }

    @Override
    public int chnRlbChnDetectListBuildExcludedAreaInPg(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInPg() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInPg() completed : {}", pnuSyncYmd, 0);
            return 0;
        }
        EntityChnDetectMast entity = entities.get(0);
        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());
        int ret = rlxMapper.rlbChnDetectListBuildExcludedArea(params);
        log.info("[{}] chnRlbChnDetectListBuildExcludedAreaInPg() completed : {}", pnuSyncYmd, ret);
        return ret;
    }

    @Override
    public int chnRlbChnDetectListBuildFailsInPg(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListBuildFailsInPg() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            log.info("[{}] chnRlbChnDetectListBuildFailsInPg() completed : {}", pnuSyncYmd, 0);
            return 0;
        }
        EntityChnDetectMast entity = entities.get(0);
        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());
        int ret = rlxMapper.rlbChnDetectListBuildFails(params);
        log.info("[{}] chnRlbChnDetectListBuildFailsInPg() completed : {}", pnuSyncYmd, ret);
        return ret;
    }

    @Override
    public int recoverChnCd3InOracleByPg(String chnDtctMstId, String pnuMstId, int batchSize) {
        // ORA-01795: 오라클 IN-list 최대 1000건 제한. 안전하게 900 으로 클램프.
        int effective = Math.min(batchSize, 900);
        String effectivePnuMstId = (pnuMstId == null || pnuMstId.isEmpty()) ? chnDtctMstId : pnuMstId;
        log.info("[{}] recoverChnCd3InOracleByPg() started. pnuMstId: {}, requested batchSize: {}, effective: {}",
            chnDtctMstId, effectivePnuMstId, batchSize, effective);
        List<String> pnus = rlxMapper.selectRecoverChnCd3PnuList(effectivePnuMstId);
        if (pnus == null || pnus.isEmpty()) {
            log.info("[{}] recoverChnCd3InOracleByPg() no target pnu. (pnuMstId: {})", chnDtctMstId, effectivePnuMstId);
            return 0;
        }
        log.info("[{}] recoverChnCd3InOracleByPg() pnu candidates: {} (pnuMstId: {})",
            chnDtctMstId, pnus.size(), effectivePnuMstId);
        int total = 0;
        for (int i = 0; i < pnus.size(); i += effective) {
            int end = Math.min(i + effective, pnus.size());
            List<String> chunk = pnus.subList(i, end);
            Map<String, Object> params = new HashMap<>();
            params.put("chnDtctMstId", chnDtctMstId);
            params.put("pnus", chunk);
            int updated = ngnpMapper.rlbChnDetectListRecoverChnCd3ByPnuList(params);
            total += updated;
            log.info("[{}] recoverChnCd3InOracleByPg() chunk [{}-{}) updated: {}, total: {}",
                chnDtctMstId, i, end, updated, total);
        }
        log.info("[{}] recoverChnCd3InOracleByPg() completed. pnuCount: {}, updated: {}",
            chnDtctMstId, pnus.size(), total);
        return total;
    }

    @Override
    public int chnRlbChnDetectListBuildFailsInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListBuildFailsInOracle() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            log.info("[{}] chnRlbChnDetectListBuildFailsInOracle() completed : {}", pnuSyncYmd, 0);
            return 0;
        }

        List<String> failedMpqdNos = chnMapper.getChnDetectFailsList(chnDtctMstId);
        if (failedMpqdNos.isEmpty()) {
            log.info("[{}] chnRlbChnDetectListBuildFailsInOracle() completed : {}", pnuSyncYmd, 0);
            return 0;
        }

        EntityChnDetectMast entity = entities.get(0);
        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("chnCd", "4");
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());

        int totalRet = 0;
        int batchSize = 500;
        for (int i = 0; i < failedMpqdNos.size(); i += batchSize) {
            int end = Math.min(i + batchSize, failedMpqdNos.size());
            params.put("mpqdNos", failedMpqdNos.subList(i, end));
            int ret = ngnpMapper.rlbChnDetectListBuildExcludedArea(params);
            totalRet += ret;
        }

        log.info("[{}] chnRlbChnDetectListBuildFailsInOracle() completed : {}", pnuSyncYmd, totalRet);
        return totalRet;
    }


    @Override
    public int chnRlbChnDetectListUpdatePrevToCurrentInOracle(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListUpdatePrevToCurrentInOracle() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            return 0;
        }
        EntityChnDetectMast entity = entities.get(0);

        // 이전 회차는 마스터에 저장된 UUID만 사용한다.
        String prevChnDtctId = entity.getPrevChnDtctId();
        if (prevChnDtctId == null || prevChnDtctId.isEmpty()) {
            throw new CdiException(CdiApiCode.ERR_BAD_REQUEST, "prevChnDtctId is required for previous-round transfer.");
        }

        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctMstId", chnDtctMstId);
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("prevChnDtctId", prevChnDtctId);
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());
        params.put("limit", 10000);

        // 매퍼가 단일 NOT IN (UNION ALL subquery) 패턴으로 변경됨 → mpqdNos 그대로 전달, chunk 분할 불필요.
        List<String> mpqdNos = chnMapper.getChnDetectMpqdList(chnDtctMstId);
        params.put("mpqdNos", mpqdNos);

        int totalRet = 0;
        while (true) {
            int ret = ngnpMapper.rlbChnDetectListUpdatePrevToCurrent(params);
            log.info("rlbChnDetectListUpdatePrevToCurrent() ret : {}", ret);
            totalRet += ret;
            if (ret < 10000) break;
        }
        log.info("mpqd_no : done");

        while (true) {
            int ret = ngnpMapper.rlbChnDetectListUpdatePrevToCurrentNoMpqd(params);
            log.info("rlbChnDetectListUpdatePrevToCurrentNoMpqd() ret : {}", ret);
            totalRet += ret;
            if (ret < 10000) break;
        }
        log.info("no mpqd_no : done");

        log.info("[{}] chnRlbChnDetectListUpdatePrevToCurrentInOracle() completed : {}", pnuSyncYmd, totalRet);
        return totalRet;
    }

    @Override
    public int chnRlbChnDetectListUpdatePrevToCurrentInPg(String pnuSyncYmd, String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectListUpdatePrevToCurrent() started [{}]", pnuSyncYmd, chnDtctMstId);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityChnDetectMast> entities = chnMapper.chnDetectMastSelect(params);
        if (entities.isEmpty()) {
            return 0;
        }
        EntityChnDetectMast entity = entities.get(0);

        // 이전 회차는 마스터에 저장된 UUID만 사용한다.
        String prevChnDtctId = entity.getPrevChnDtctId();
        if (prevChnDtctId == null || prevChnDtctId.isEmpty()) {
            throw new CdiException(CdiApiCode.ERR_BAD_REQUEST, "prevChnDtctId is required for previous-round transfer.");
        }

        params.put("pnuSyncYmd", pnuSyncYmd);
        params.put("cprsYr", entity.getCprsYr());
        params.put("crtrYr", entity.getCrtrYr());
        params.put("chnDtctSno", entity.getChnDtctSno());
        params.put("chnDtctMstId", chnDtctMstId);
        params.put("chnDtctId", entity.getChnDtctId());
        params.put("prevChnDtctId", prevChnDtctId);
        params.put("reqEpno", chnDetectConfig.getSystemEpno());
        params.put("reqIp", chnDetectConfig.getSystemIp());
        params.put("limit", 10000);

        // 매퍼가 단일 NOT IN literal list 패턴으로 변경됨 → mpqdNos 그대로 전달, chunk 분할 불필요.
        List<String> mpqdNos = chnMapper.getChnDetectMpqdList(chnDtctMstId);
        params.put("mpqdNos", mpqdNos);

        int totalRet = 0;
        while (true) {
            int ret = rlxMapper.rlbChnDetectListUpdatePrevToCurrent(params);
            totalRet += ret;
            if (ret < 10000) break;
        }

        log.info("[{}] chnRlbChnDetectListUpdatePrevToCurrent() completed : {}", pnuSyncYmd, totalRet);
        return totalRet;
    }


    // ====================================================================================================
    // ====================================================================================================

    @Override
    public int chnRlbChnDetectTotalBuild(String chnDtctMstId, String reqEpno, String reqIp) {
        log.info("[{}] chnRlbChnDetectTotalBuild() started", chnDtctMstId);
        rlxMapper.rlbChnDetectTotalRemove(chnDtctMstId);
        int ret = rlxMapper.rlbChnDetectTotalBuild(chnDtctMstId, chnDetectConfig.getSystemEpno(), chnDetectConfig.getSystemIp());
        log.info("[{}] chnRlbChnDetectTotalBuild() completed : {}", chnDtctMstId, ret);
        return ret;
    }

    // ====================================================================================================

    // ====================================================================================================

    @Override
    public int chnRlbChnDetectTotalSyncInto(String chnDtctMstId) {
        // ngnpMapper.rlbChnDetectTotalRemove();
        int count = 0;
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctMstId", chnDtctMstId);
        List<EntityRlbChnDetectTotal> entities = rlxMapper.rlbChnDetectTotalSelect(params);
        for (EntityRlbChnDetectTotal entity : entities) {
            int res = ngnpMapper.rlbChnDetectTotalUpsert(entity);
            count += res;
        }
        return count;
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

    @Override
    public List<EntityRlbChnDetectList> chnRlbChnDetectListfromPg(String chnDtctId, String yyyymmdd, String reqEpno, String reqIp) {
        log.info("chnRlbChnDetectListfromPg (Postgres) started. id: {}, date: {}", chnDtctId, yyyymmdd);

        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctId", chnDtctId);
        if (yyyymmdd != null && !yyyymmdd.isEmpty()) {
            params.put("chgDt", yyyymmdd);
            params.put("stbltYn", "N");
            params.put("chnCds", List.of("1", "2"));
        } else {
            params.put("chgYn", "Y");
            params.put("chnCds", List.of("1", "2"));
        }
        // yyyymmdd 파라미터가 있을 경우 filter용으로 사용 가능하나, rlbChnDetectListSelect는 기본적으로 mstId나 id 기반 조회
        // 요구사항에 따라 1번에서 가져온 데이터를 보여준다고 했으므로, Postgres의 데이터를 조회
        List<EntityRlbChnDetectList> entities = rlxMapper.rlbChnDetectListSelect(params);

        log.info("chnRlbChnDetectListfromPg (Postgres) completed. {}.", entities.size());
        return entities;
    }

    @Override
    public EntityRlbChnDetectList chnRlbChnDetectListFromPgByObjtId(String chnDtctObjtId, String reqEpno, String reqIp) {
        log.info("chnRlbChnDetectListFromPgByObjtId (Postgres) started. objtId: {}", chnDtctObjtId);

        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctObjtId", chnDtctObjtId);
        List<EntityRlbChnDetectList> entities = rlxMapper.rlbChnDetectListSelect(params);

        if (entities == null || entities.isEmpty()) {
            return null;
        }

        return entities.get(0);
    }

    @Override
    public EntityRlbChnDetectList updateRlbChnDetectListLblYn(String chnDtctObjtId, String lblYn, String reqEpno, String reqIp) {
        log.info("updateRlbChnDetectListLblYn started. objtId: {}, lblYn: {}", chnDtctObjtId, lblYn);

        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctObjtId", chnDtctObjtId);
        params.put("lblYn", lblYn);
        params.put("reqEpno", reqEpno);
        params.put("reqIp", reqIp);

        // 1. Update Postgres
        rlxMapper.updateRlbChnDetectListLblYn(params);

        // 2. Update Oracle
        ngnpMapper.updateRlbChnDetectListLblYn(params);

        // 3. Return the updated record from Postgres
        List<EntityRlbChnDetectList> entities = ngnpMapper.rlbChnDetectListSelect(params);
        return (entities != null && !entities.isEmpty()) ? entities.get(0) : null;
    }

    public int chnRlbChnDetectListSyncNoChange(String yyyymmdd) {
        log.info("chnRlbChnDetectListSyncNoChange started for date: {}, chnCd: {}", yyyymmdd);
        Map<String, Object> params = new HashMap<>();
        params.put("chgDt", yyyymmdd);
        params.put("stbltYn", "N");

        List<EntityRlbChnDetectList> oracleEntities = ngnpMapper.rlbChnDetectListSyncSelect(params);
        int count = 0;
        if (oracleEntities != null && !oracleEntities.isEmpty()) {
            for (EntityRlbChnDetectList entity : oracleEntities) {
                if("0".equals(entity.getChnCd()) || "3".equals(entity.getChnCd()) || "4".equals(entity.getChnCd())) {
                    count += rlxMapper.rlbChnDetectListSyncUpsertWithPoint(entity);
                }else {
                    count += rlxMapper.rlbChnDetectListUpdateStblt(entity);
                }
            }
        }
        log.info("chnRlbChnDetectListSyncNoChange completed for chnCd: {}. synced count: {}", count);
        return count;
    }

    @Override
    public List<EntityRlbChnDetectList> getRlbChnDetectListNoChangeByChnDtctId(String chnDtctId, String yyyymmdd, String reqEpno, String reqIp) {
        log.info("getRlbChnDetectListNoChangeByChnDtctId started. id: {}, date: {}, epno: {}, ip: {}", chnDtctId, yyyymmdd, reqEpno, reqIp);
        Map<String, Object> params = new HashMap<>();
        params.put("chnDtctId", chnDtctId);
        if (yyyymmdd != null && !yyyymmdd.isEmpty()) {
            params.put("chgDt", yyyymmdd);
            params.put("chnCd", "0");
            params.put("stbltYn", "N");
        } else {
            params.put("chnCd", "0");
            params.put("stbltYn", "N");
        }
        return rlxMapper.rlbChnDetectListSelect(params);
    }

    @Override
    public EntityRlbChnDetectList updateRlbChnDetectNoChangeLblYn(String pnu_chnDtctId, String lblYn, String reqEpno, String reqIp) {
        log.info("updateRlbChnDetectNoChangeLblYn started. pnuAndId: {}, lblYn: {}", pnu_chnDtctId, lblYn);
        String pnu = null;
        String chnDtctId = pnu_chnDtctId;
        if (pnu_chnDtctId.contains("_")) {
            String[] parts = pnu_chnDtctId.split("_");
            pnu = parts[0];
            chnDtctId = parts[1];
        }

        if (pnu == null || chnDtctId == null) {
            return null; // Both parameters are required for multikey lookup
        }

        // dtct-id로 탐지년도 대상년도 차수를 구함
        Map<String, Object> mstParams = new HashMap<>();
        mstParams.put("chnDtctId", chnDtctId);
        List<EntityChnDetectMast> mastList = chnMapper.chnDetectMastSelect(mstParams);
        if (mastList == null || mastList.isEmpty()) {
            return null;
        }
        EntityChnDetectMast mast = mastList.get(0);

        // pnu 와 멀티키로 해당 값을 찾는 방식 (Oracle DB)
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("pnu", pnu);
        updateParams.put("cprsYr", mast.getCprsYr());
        updateParams.put("crtrYr", mast.getCrtrYr());
        updateParams.put("chnDtctSno", mast.getChnDtctSno());
        updateParams.put("lblYn", lblYn);
        updateParams.put("reqEpno", reqEpno);
        updateParams.put("reqIp", reqIp);

        // Update Postgres
        rlxMapper.updateRlbChnDetectListLblYn(updateParams);

        // Update Oracle
        ngnpMapper.updateRlbChnDetectListLblYn(updateParams);

        // Fetch back latest state (from Oracle)
        List<EntityRlbChnDetectList> entities = ngnpMapper.rlbChnDetectListSelect(updateParams);
        return (entities != null && !entities.isEmpty()) ? entities.get(0) : null;
    }

    /**
     * 변화없음 라벨여부 갱신 (대장번호 기준). pathVariable 형식: {ldgno}_{chnDtctId}
     * PNU 기준 API는 PG에서 대표 LDGNO를 확인하며, 이 API는 LDGNO를 직접 전달받는다.
     */
    @Override
    public EntityRlbChnDetectList updateRlbChnDetectNoChangeLblYnByLdgno(String ldgno_chnDtctId, String lblYn, String reqEpno, String reqIp) {
        log.info("updateRlbChnDetectNoChangeLblYnByLdgno started. ldgnoAndId: {}, lblYn: {}", ldgno_chnDtctId, lblYn);
        if (ldgno_chnDtctId == null || ldgno_chnDtctId.isEmpty()) {
            return null;
        }
        // ldgno 자체에 '_' 가 포함될 가능성을 고려하여 마지막 '_' 기준으로 분리 (chnDtctId 는 UUID 로 '_' 없음)
        int idx = ldgno_chnDtctId.lastIndexOf('_');
        if (idx <= 0 || idx >= ldgno_chnDtctId.length() - 1) {
            return null; // Both ldgno and chnDtctId are required for multikey lookup
        }
        String ldgno = ldgno_chnDtctId.substring(0, idx);
        String chnDtctId = ldgno_chnDtctId.substring(idx + 1);

        // dtct-id로 탐지년도 대상년도 차수를 구함
        Map<String, Object> mstParams = new HashMap<>();
        mstParams.put("chnDtctId", chnDtctId);
        List<EntityChnDetectMast> mastList = chnMapper.chnDetectMastSelect(mstParams);
        if (mastList == null || mastList.isEmpty()) {
            return null;
        }
        EntityChnDetectMast mast = mastList.get(0);

        // ldgno 와 멀티키로 해당 값을 찾는 방식
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("ldgno", ldgno);
        updateParams.put("cprsYr", mast.getCprsYr());
        updateParams.put("crtrYr", mast.getCrtrYr());
        updateParams.put("chnDtctSno", mast.getChnDtctSno());
        updateParams.put("lblYn", lblYn);
        updateParams.put("reqEpno", reqEpno);
        updateParams.put("reqIp", reqIp);

        // Update Postgres
        rlxMapper.updateRlbChnDetectListLblYn(updateParams);

        // Update Oracle
        ngnpMapper.updateRlbChnDetectListLblYn(updateParams);

        // Fetch back latest state (from Oracle)
        List<EntityRlbChnDetectList> entities = ngnpMapper.rlbChnDetectListSelect(updateParams);
        return (entities != null && !entities.isEmpty()) ? entities.get(0) : null;
    }

}
