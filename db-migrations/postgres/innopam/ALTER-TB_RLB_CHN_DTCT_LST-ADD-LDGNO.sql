-- 2026-09-21 TB_RLB_CHN_DTCT_LST 에 대장번호(LDGNO) 컬럼 추가 (운영 DB 는 이미 반영됨 - 참고/재현용)
-- 행 단위는 기존대로 pnu 이며, LDGNO 에는 해당 pnu 의 토지대장(SUBSTRING(LDGNO,9,1)='A', DEL_YN='N') 중 MIN(LDGNO) 1건을 담는다.

ALTER TABLE public.TB_RLB_CHN_DTCT_LST ADD COLUMN IF NOT EXISTS LDGNO VARCHAR(20) NULL;
COMMENT ON COLUMN public.TB_RLB_CHN_DTCT_LST.LDGNO IS '대장번호';

-- 대장번호 기준 라벨 API (POST /rlb/dtct/no-change/ldgno/{ldgno}_{chnDtctId}/lbl/{lblYn}) 의 UPDATE 용
CREATE INDEX IF NOT EXISTS ix_TB_RLB_CHN_DTCT_LST_n09 ON public.TB_RLB_CHN_DTCT_LST (LDGNO, CPRS_YR, CRTR_YR, CHN_DTCT_SNO);

-- 국유재산 대장 상세: pnu 조인(rlbChnDetectListBuild, docs/작업/20260921/fill-ldgno.sql) 용 (없으면 권장, 기존과 동일한 조인 패턴)
CREATE INDEX IF NOT EXISTS ix_TB_RLA_LDGR_BAS_CONT_n01 ON public.TB_RLA_LDGR_BAS_CONT (PNU_SYNC_YMD, PNU);
