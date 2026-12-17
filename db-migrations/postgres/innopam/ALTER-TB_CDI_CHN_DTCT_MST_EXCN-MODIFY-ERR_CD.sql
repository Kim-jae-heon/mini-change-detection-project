-- 2026-11-29 오류코드 컬럼 확장: VARCHAR(2) → VARCHAR(10)
-- 오류코드가 CdiApiCode enum(6자리, 예: 901000·999999)으로 바뀌었으나 DDL이 2자리로 남아 있어,
-- 파이프라인 오류를 기록하는 INSERT 자체가 실패 → 백그라운드 스레드가 오류를 남기지 못하고 종료되는 문제가 있었음.
-- 기존 DB에 실행. 새로 만드는 DB는 TB_CDI_CHN_DTCT_MST_EXCN.sql 에 반영되어 있음.
ALTER TABLE public.TB_CDI_CHN_DTCT_MST_EXCN
    ALTER COLUMN err_cd TYPE VARCHAR(10);
