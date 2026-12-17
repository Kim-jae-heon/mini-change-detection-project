-- 2026-10-19 이전 회차 UUID를 저장하여 마스터 재조회 후에도 유지한다.
-- 기존 DB에는 애플리케이션 배포 전에 실행한다. 기존 행은 NULL을 유지한다.
ALTER TABLE public.TB_CDI_CHN_DTCT_MST
    ADD COLUMN IF NOT EXISTS prev_chn_dtct_id VARCHAR(40) NULL;

COMMENT ON COLUMN public.TB_CDI_CHN_DTCT_MST.prev_chn_dtct_id IS '이전회차변화탐지ID';
