-- 2026-11-29 회차별 국유재산 판정 건수 (TB_RLB_CHN_DTCT_LST 행 수)
-- 2026-04-09 커밋 '카운트 추가'에서 매퍼(ChnMapper.xml)에 추가됐으나 DDL에 반영되지 않았던 컬럼.
-- NAT_PROP 단계의 chnDetectMastUpdateRlbDtctCnt 가 값을 채운다. 기존 행은 NULL 유지.
-- 기존 DB에 실행. 새로 만드는 DB는 TB_CDI_CHN_DTCT_MST.sql 에 포함되어 있음
-- (이 디렉터리는 파일명 순으로 실행되어 ALTER-* 가 테이블 생성보다 먼저 돌기 때문).
ALTER TABLE public.TB_CDI_CHN_DTCT_MST
    ADD COLUMN IF NOT EXISTS rlb_dtct_cnt NUMERIC(10) NULL;

COMMENT ON COLUMN public.TB_CDI_CHN_DTCT_MST.rlb_dtct_cnt IS '국유재산판정건수';
