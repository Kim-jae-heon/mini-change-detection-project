CREATE TABLE TB_CDI_ADM_DTCT_MST (
	adm_dtct_mst_id		BIGSERIAL				NOT	NULL,
	xlsx_pth_nm			VARCHAR(500)				NULL,
	cprs_yr				VARCHAR(4)					NULL,
	crtr_yr				VARCHAR(4)					NULL,
	rmk					VARCHAR(4000)				NULL,
	crt_dt				TIMESTAMP				NOT NULL,
	crt_epno			VARCHAR(6)				NOT NULL,
	crt_ip				VARCHAR(15)				NOT NULL,
	chg_dt 				TIMESTAMP 				NOT NULL,
	chg_epno 			VARCHAR(6) 				NOT NULL,
	chg_ip 				VARCHAR(15) 			NOT NULL,
	del_yn 				VARCHAR(1) 				NOT NULL DEFAULT 'N'::character varying,
	CONSTRAINT pk_TB_CDI_ADM_DTCT_MST 		PRIMARY KEY (adm_dtct_mst_id)
);

COMMENT ON TABLE  TB_CDI_ADM_DTCT_MST 					IS '행정재산탐지마스터';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.adm_dtct_mst_id	IS '행정재산탐지마스터ID';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.xlsx_pth_nm		IS '엑셀경로명';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.cprs_yr			IS '비교년도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.crtr_yr			IS '기준년도';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.rmk				IS '비고';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.crt_dt			IS '생성일시';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.crt_epno			IS '생성사원번호';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.crt_ip			IS '생성IP';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.chg_dt			IS '변경일시';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.chg_epno			IS '변경사원번호';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.chg_ip			IS '변경IP';
COMMENT ON COLUMN TB_CDI_ADM_DTCT_MST.del_yn			IS '삭제여부';
