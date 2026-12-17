CREATE TABLE TB_CDI_ADM_DTCT_MPNG (
    adm_pnu_dtct_id		BIGSERIAL				NOT NULL,
    adm_dtct_mst_id		BIGINT					NOT NULL,
	cprs_yr 			VARCHAR(4) 				NOT NULL,
	crtr_yr				VARCHAR(4)				NOT NULL,
	chn_dtct_sno		VARCHAR(3)				NOT NULL,
	chn_dtct_mst_id 	BIGINT					NOT NULL,
	chn_dtct_cont_id 	BIGINT					NOT NULL,
	mpqd_no				VARCHAR(10)					NULL,
	chn_dtct_id			VARCHAR(40)					NULL,
	chn_dtct_objt_id	VARCHAR(40)					NULL,
	lrm_sync_ymd		VARCHAR(8)					NULL,
	pnu 				VARCHAR(19) 				NULL,
	pnu_sqms			NUMERIC(19, 9)				NULL,
	addr				VARCHAR(200)				NULL,
	pnu_dtct_sqms		NUMERIC(19, 9)				NULL,
	chn_dtct_sqms		NUMERIC(19, 9)				NULL,
	chn_cd				VARCHAR(20)					NULL,
	chn_dtct_prob		NUMERIC(4,1)				NULL,
	bf_cls_cd			VARCHAR(3) 				NULL,
	bf_cls_prob			NUMERIC(4,1)				NULL,
	af_cls_cd 			VARCHAR(3) 				NULL,
	af_cls_prob			NUMERIC(4,1)				NULL,
	crt_dt 				TIMESTAMP				NOT NULL,
	CONSTRAINT pk_TB_CDI_ADM_DTCT_MPNG				PRIMARY KEY (adm_pnu_dtct_id)
);

CREATE INDEX ix_CDI_ADM_DTCT_MPNG_n01 ON TB_CDI_ADM_DTCT_MPNG (pnu);
CREATE INDEX ix_CDI_ADM_DTCT_MPNG_n02 ON TB_CDI_ADM_DTCT_MPNG (pnu, cprs_yr, crtr_yr, chn_dtct_sno, chn_dtct_mst_id, chn_dtct_cont_id);

COMMENT ON TABLE  TB_CDI_ADM_DTCT_MPNG 						IS '행정재산탐지맵핑';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.adm_pnu_dtct_id			IS 'PNU코드탐지ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.adm_dtct_mst_id		IS '행정재산탐지마스터ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.cprs_yr				IS '비교연도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.crtr_yr				IS '기준년도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_sno			IS '변화탐지순번';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_mst_id		IS '변화탐지마스터ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_cont_id		IS '변화탐지콘텐츠ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.mpqd_no				IS '도곽번호';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_id			IS '변화탐지ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_objt_id		IS '변화탐지객체ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.lrm_sync_ymd			IS '지적도동기화일자';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.pnu					IS 'PNU코드';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.pnu_sqms				IS 'PNU면적';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.pnu_dtct_sqms		IS 'PNU탐지면적';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_sqms		IS '변화탐지면적';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_cd				IS '변화코드';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.chn_dtct_prob		IS '변화탐지정확도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.bf_cls_cd			IS '이전분류코드';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.bf_cls_prob			IS '이전분류정확도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.af_cls_cd			IS '이후분류코드';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.af_cls_prob			IS '이후분류정확도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.crt_dt				IS '생성일시';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MPNG.addr					IS '주소';