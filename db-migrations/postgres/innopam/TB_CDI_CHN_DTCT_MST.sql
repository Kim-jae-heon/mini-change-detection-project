CREATE TABLE TB_CDI_CHN_DTCT_MST (
	chn_dtct_mst_id		BIGSERIAL				NOT	NULL,
	cprs_yr 			VARCHAR(4) 				NOT	NULL,
	crtr_yr				VARCHAR(4)				NOT	NULL,
	chn_dtct_sno		VARCHAR(3)				NOT	NULL,
	chn_dtct_id			VARCHAR(40)					NULL,
	prev_chn_dtct_id		VARCHAR(40)					NULL,
	chn_dtct_cnt		NUMERIC(10)					NULL,
	rlb_dtct_cnt		NUMERIC(10)					NULL,
	pnu_mpng_cnt		NUMERIC(10)					NULL,
	lrm_sync_ymd		VARCHAR(8)					NULL,
	path_nm				VARCHAR(500)				NULL,
	rmk					VARCHAR(4000)				NULL,
	crt_dt				TIMESTAMP				NOT	NULL,
	crt_epno			VARCHAR(6)				NOT	NULL,
	crt_ip				VARCHAR(15)				NOT	NULL,
	chg_dt				TIMESTAMP					NULL,
	chg_epno			VARCHAR(6)					NULL,
	chg_ip				VARCHAR(15)					NULL,
	del_yn				VARCHAR(1)				NOT	NULL DEFAULT 'N'::character varying,
	is_nationwide         boolean				NOT	NULL DEFAULT FALSE,
	CONSTRAINT pk_TB_CDI_CHN_DTCT_MST				PRIMARY KEY (chn_dtct_mst_id)
);

COMMENT ON TABLE  TB_CDI_CHN_DTCT_MST					IS '탐지마스터';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chn_dtct_mst_id	IS '변화탐지마스터ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.is_nationwide		IS '전국데이터여부';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.cprs_yr			IS '비교연도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.crtr_yr			IS '기준년도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chn_dtct_sno		IS '변화탐지순번';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chn_dtct_id		IS '변화탐지ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.prev_chn_dtct_id	IS '이전회차변화탐지ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chn_dtct_cnt		IS '변화탐지건수';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.rlb_dtct_cnt		IS '국유재산판정건수';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.pnu_mpng_cnt		IS '지번매핑건수';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.lrm_sync_ymd		IS '지적도동기화일자';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.path_nm			IS '경로명';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.rmk				IS '비고';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.crt_dt			IS '생성일시';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.crt_epno			IS '생성사원번호';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.crt_ip			IS '생성IP';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chg_dt			IS '변경일시';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chg_epno			IS '변경사원번호';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.chg_ip			IS '변경IP';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_MST.del_yn			IS '삭제여부';
