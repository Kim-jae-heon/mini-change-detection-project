package com.innopam.kcd.cdi.scheduler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.innopam.kcd.cdi.service.RlxService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 변화없음 detection 데이터 동기화 스케쥴러
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RlxScheduler {

    private final RlxService rlxService;

    /**
     * 테스트를 위해 3분에 한번씩 호출 (운영 시 "0 0 0 * * *" 로 변경 필요)
     */
    @Scheduled(cron = "0 0 0 * * *")
    // @Scheduled(cron = "0 * * * * *")
    public void chnRlbChnDetectListSyncNoChangeDaily() {
        String yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        log.info("Daily Scheduler - chnRlbChnDetectListSyncNoChangeDaily started for {}", yesterday);
        try {
            int count0 = rlxService.chnRlbChnDetectListSyncNoChange(yesterday);
            log.info("Daily Scheduler - chnRlbChnDetectListSyncNoChangeDaily completed. Synced: {} records", count0);
        } catch (Exception e) {
            log.error("Daily Scheduler - chnRlbChnDetectListSyncNoChangeDaily failed", e);
        }
    }

}
