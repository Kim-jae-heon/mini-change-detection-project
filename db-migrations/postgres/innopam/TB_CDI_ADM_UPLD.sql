CREATE TABLE TB_CDI_ADM_UPLD (
    adm_dtct_mst_id		BIGINT					NOT NULL,
	pnu 				VARCHAR(19) 			NOT NULL,
	addr				VARCHAR(200)				NULL,
	crt_dt 				TIMESTAMP				NOT NULL,
	CONSTRAINT pk_TB_CDI_ADM_UPLD				PRIMARY KEY (adm_dtct_mst_id, pnu)
);


COMMENT ON TABLE  TB_CDI_ADM_UPLD 						IS '행정재산업로드';
COMMENT ON COLUMN TB_CDI_ADM_UPLD.adm_dtct_mst_id		IS '행정재산탐지마스터ID';
COMMENT ON COLUMN TB_CDI_ADM_UPLD.pnu					IS 'PNU코드';
COMMENT ON COLUMN TB_CDI_ADM_UPLD.crt_dt				IS '생성일시';