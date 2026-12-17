package com.innopam.kcd.cdi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.innopam.kcd.cdi.config.ChnDetectConfig;
import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasCont;
import com.innopam.kcd.cdi.entity.EntityRlaLdgrBasMast;
import com.innopam.kcd.cdi.mapper.oracle.NgnpMapper;
import com.innopam.kcd.cdi.mapper.postgres.RlxMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 국유재산 대장 동기화의 PostgreSQL 쓰기 트랜잭션 경계.
 *
 * <p>이 Bean의 메서드가 반환될 때 PostgreSQL INSERT는 commit 또는 rollback까지
 * 완료된다. 따라서 호출자는 반환 뒤에 공간 UPDATE를 실행해도 미종료 INSERT
 * 트랜잭션의 row lock을 기다리지 않는다.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RlxTransactionService {

    private final RlxMapper rlxMapper;
    private final NgnpMapper ngnpMapper;
    private final ChnDetectConfig chnDetectConfig;

    /**
     * Oracle 대장 조회부터 PostgreSQL 적재·확정까지 한 호출 경계에서 수행한다.
     * 이 메서드는 반드시 다른 Spring Bean에서 호출해야 transaction proxy가 적용된다.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int chnRlaLdgrBasSyncFrom(
        String pnuSyncYmd,
        int batchSize
    ) {
        rlxMapper.rlaLdgrBasContRemove(pnuSyncYmd);
        rlxMapper.rlaLdgrBasMastRemove(pnuSyncYmd);
        rlxMapper.rlaLdgrBasMastUpsert(
            EntityRlaLdgrBasMast.builder()
                .pnuSyncYmd(pnuSyncYmd)
                .crtEpno(chnDetectConfig.getSystemEpno())
                .crtIp(chnDetectConfig.getSystemIp())
                .chgEpno(chnDetectConfig.getSystemEpno())
                .chgIp(chnDetectConfig.getSystemIp())
                .delYn("N")
                .build()
        );

        int count = 0;
        boolean batch = batchSize != 0;
        Map<String, Object> params = new HashMap<>();
        List<EntityRlaLdgrBasCont> entities = ngnpMapper.rlaLdgrBasSelect(params);
        List<EntityRlaLdgrBasCont> list = new ArrayList<>();
        for (EntityRlaLdgrBasCont entity : entities) {
            entity.setPnuSyncYmd(pnuSyncYmd);
            if (batch) {
                list.add(entity);
                if (batchSize <= list.size()) {
                    rlxMapper.rlaLdgrBasContInsertList(list);
                    count += list.size();
                    log.info("[{}]rlaLdgrBasSync inserted count: {}", pnuSyncYmd, count);
                    list.clear();
                }
            } else {
                rlxMapper.rlaLdgrBasContInsert(entity);
                count++;
                if (count % batchSize == 0) {
                    log.info("[{}]rlaLdgrBasSync inserted count: {}", pnuSyncYmd, count);
                }
            }
        }
        if (batch && !list.isEmpty()) {
            rlxMapper.rlaLdgrBasContInsertList(list);
            count += list.size();
            log.info("[{}]rlaLdgrBasSync inserted count: {}", pnuSyncYmd, count);
        }
        return count;
    }
}
