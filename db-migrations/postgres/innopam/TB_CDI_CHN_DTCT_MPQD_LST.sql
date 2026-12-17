CREATE SEQUENCE TB_CDI_CHN_DTCT_MPQD_LST_ID_SEQ
	INCREMENT BY 1
	START WITH 1
	MINVALUE 1
	MAXVALUE 9223372036854775807
	CACHE 1;

CREATE TABLE TB_CDI_CHN_DTCT_MPQD_LST (
	id					BIGINT						NOT NULL DEFAULT nextval('TB_CDI_CHN_DTCT_MPQD_LST_ID_SEQ'::regclass),
	cprs_yr				VARCHAR(4)					NOT NULL,
	crtr_yr				VARCHAR(4)					NOT NULL,
	chn_dtct_sno		VARCHAR(3)					NOT NULL,
	mpqd_no				VARCHAR(10)					NOT NULL,
	chn_dtct_mst_id		BIGINT						NOT NULL,
	crt_dt				TIMESTAMP					NOT NULL DEFAULT NOW(),
	CONSTRAINT pk_TB_CDI_CHN_DTCT_MPQD_LST PRIMARY KEY (id)
);

CREATE INDEX ix_TB_CDI_CHN_DTCT_MPQD_LST_cprs_crtr_sno	ON TB_CDI_CHN_DTCT_MPQD_LST (cprs_yr, crtr_yr, chn_dtct_sno);
CREATE INDEX ix_TB_CDI_CHN_DTCT_MPQD_LST_mpqd_no		ON TB_CDI_CHN_DTCT_MPQD_LST (mpqd_no);

COMMENT ON TABLE  TB_CDI_CHN_DTCT_MPQD_LST					IS '도엽별최신탐지목록';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.id				IS 'ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.cprs_yr			IS '비교연도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.crtr_yr			IS '대상년도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.chn_dtct_sno		IS '실행차수';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.mpqd_no			IS '도엽번호';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.chn_dtct_mst_id	IS '변화탐지마스터ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MPQD_LST.crt_dt			IS '생성일시';

/*
-- 데이터 추출 및 삽입 예시 쿼리 (비교년도와 대상년도를 통해 각 도엽의 가장 최신 실행차수를 추출)
INSERT INTO TB_CDI_CHN_DTCT_MPQD_LST (cprs_yr, crtr_yr, chn_dtct_sno, mpqd_no, chn_dtct_mst_id)
SELECT DISTINCT ON (mpqd_no)
    cprs_yr,
    crtr_yr,
    chn_dtct_sno,
    mpqd_no,
    chn_dtct_mst_id
FROM 
    TB_CDI_CHN_DTCT_CONT_PARTITION
WHERE 
    cprs_yr = '2024'  -- 예시
    AND crtr_yr = '2025' -- 예시
ORDER BY 
    mpqd_no, 
    LPAD(chn_dtct_sno, 10, '0') DESC;
*/