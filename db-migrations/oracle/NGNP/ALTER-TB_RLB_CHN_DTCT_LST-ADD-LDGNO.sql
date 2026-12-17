-- 2026-09-21 TB_RLB_CHN_DTCT_LST 에 대장번호(LDGNO) 컬럼 추가 (운영 DB 는 이미 반영됨 - 참고/재현용)
-- 행 단위는 기존대로 pnu 이며, LDGNO 에는 해당 pnu 의 토지대장(SUBSTR(LDGNO,9,1)='A', DEL_YN='N') 중 MIN(LDGNO) 1건을 담는다.
-- 따라서 PK (PNU_DTCT_ID, PNU, CPRS_YR, CRTR_YR, CHN_DTCT_SNO) 는 변경 없이 그대로 유효하다. (변화없음 행 PNU_DTCT_ID=0 도 pnu 당 1건)

ALTER TABLE TB_RLB_CHN_DTCT_LST ADD (LDGNO VARCHAR2(20) NULL);
COMMENT ON COLUMN TB_RLB_CHN_DTCT_LST.LDGNO IS '대장번호';

-- 대장번호 기준 라벨 API (POST /rlb/dtct/no-change/ldgno/{ldgno}_{chnDtctId}/lbl/{lblYn}) 의 UPDATE/SELECT 용.
-- 없으면 LDGNO 조건이 full scan 이 된다. (pnu 기준 API 는 기존 PNU 인덱스 사용)
CREATE INDEX ix_TB_RLB_CHN_DTCT_LST_n08 ON TB_RLB_CHN_DTCT_LST (LDGNO, CPRS_YR, CRTR_YR, CHN_DTCT_SNO);
