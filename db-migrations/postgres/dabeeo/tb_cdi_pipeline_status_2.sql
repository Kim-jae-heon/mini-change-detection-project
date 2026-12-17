-- 외부 시스템이 조회하는 변화탐지 파이프라인 진행 상태 (연계 DB: kcmco_cds)
-- 2026-04-08 커밋 '기존 db schema를 단순화하고 로직 수정'부터 BE(KamcoCdsMapper.xml)는 이 _2 테이블을 사용함.
-- 기존 tb_cdi_pipeline_status 정의 + 단계별 진행률 컬럼(원본 docs/작업/20260413/task-5-alter-table.sql)을 합친 것.
CREATE TABLE IF NOT EXISTS tb_cdi_pipeline_status_2 (
    chn_dtct_id     VARCHAR(40) PRIMARY KEY,
    ready_status     VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (ready_status IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    load_status      VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (load_status IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    mpng_status      VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (mpng_status IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    nat_prop_status  VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (nat_prop_status IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    done_status      VARCHAR(10) NOT NULL DEFAULT 'NONE' CHECK (done_status IN ('NONE', 'RUNNING', 'ERROR', 'DONE')),
    ready_started_at     TIMESTAMP NULL, ready_ended_at     TIMESTAMP NULL,
    load_started_at      TIMESTAMP NULL, load_ended_at      TIMESTAMP NULL,
    mpng_started_at      TIMESTAMP NULL, mpng_ended_at      TIMESTAMP NULL,
    nat_prop_started_at  TIMESTAMP NULL, nat_prop_ended_at  TIMESTAMP NULL,
    done_started_at      TIMESTAMP NULL, done_ended_at      TIMESTAMP NULL,
    ready_tot_cnt      INTEGER DEFAULT 0, ready_prcs_cnt      INTEGER DEFAULT 0, ready_prog_rt      INTEGER DEFAULT 0, ready_est_tm      BIGINT DEFAULT 0,
    load_tot_cnt       INTEGER DEFAULT 0, load_prcs_cnt       INTEGER DEFAULT 0, load_prog_rt       INTEGER DEFAULT 0, load_est_tm       BIGINT DEFAULT 0,
    mpng_tot_cnt       INTEGER DEFAULT 0, mpng_prcs_cnt       INTEGER DEFAULT 0, mpng_prog_rt       INTEGER DEFAULT 0, mpng_est_tm       BIGINT DEFAULT 0,
    nat_prop_tot_cnt   INTEGER DEFAULT 0, nat_prop_prcs_cnt   INTEGER DEFAULT 0, nat_prop_prog_rt   INTEGER DEFAULT 0, nat_prop_est_tm   BIGINT DEFAULT 0,
    done_tot_cnt       INTEGER DEFAULT 0, done_prcs_cnt       INTEGER DEFAULT 0, done_prog_rt       INTEGER DEFAULT 0, done_est_tm       BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
