CREATE TABLE TB_CDI_CHN_DTCT_CONT_PARTITION (
	chn_dtct_cont_id	BIGSERIAL					NOT	NULL,
	chn_dtct_mst_id		BIGINT						NOT	NULL,
	cprs_yr 			VARCHAR(4) 					NOT	NULL,
	crtr_yr				VARCHAR(4)					NOT	NULL,
	chn_dtct_sno		VARCHAR(3)					NOT	NULL,
	mpqd_no				VARCHAR(10)						NULL,
	chn_dtct_id			VARCHAR(40)						NULL,
	chn_dtct_objt_id	VARCHAR(40)						NULL,
	chn_dtct_polygon	geometry(Geometry, 5186)		NULL,
	chn_dtct_sqms		NUMERIC(19, 9)					NULL,
	chn_cd				VARCHAR(2)						NULL,
	chn_dtct_json		TEXT							NULL,
	chn_dtct_prob		NUMERIC(4,1)					NULL,
	bf_cls_cd			VARCHAR(3)						NULL,
	bf_cls_prob			NUMERIC(4,1)					NULL,
	af_cls_cd			VARCHAR(3)						NULL,
	af_cls_prob			NUMERIC(4,1)					NULL,
	crt_dt				TIMESTAMP					NOT NULL,
	crt_epno			VARCHAR(6)					NOT NULL,
	crt_ip				VARCHAR(15)					NOT NULL,
	del_yn				VARCHAR(1)					NOT NULL DEFAULT 'N'::character varying,
	CONSTRAINT pk_TB_CDI_CHN_DTCT_CONT_PARTITION 		PRIMARY KEY (chn_dtct_mst_id, chn_dtct_cont_id)
) PARTITION BY LIST(chn_dtct_mst_id);

CREATE INDEX ix_TB_CDI_CHN_DTCT_CONT_chn_dtct_mst_id			ON TB_CDI_CHN_DTCT_CONT_PARTITION (chn_dtct_mst_id);
CREATE INDEX ix_TB_CDI_CHN_DTCT_CONT_chn_dtct_mst_id_cont_id	ON TB_CDI_CHN_DTCT_CONT_PARTITION (chn_dtct_mst_id, chn_dtct_cont_id);
CREATE INDEX ix_TB_CDI_CHN_DTCT_CONT_chn_dtct_mst_id_mpqd_no	ON TB_CDI_CHN_DTCT_CONT_PARTITION (chn_dtct_mst_id, mpqd_no);
CREATE INDEX ix_TB_CDI_CHN_DTCT_CONT_chn_dtct_objt_id			ON TB_CDI_CHN_DTCT_CONT_PARTITION (chn_dtct_objt_id);
CREATE INDEX ix_TB_CDI_CHN_DTCT_CONT_chn_dtct_polygon_gist		ON TB_CDI_CHN_DTCT_CONT_PARTITION USING gist (chn_dtct_polygon);

COMMENT ON TABLE  TB_CDI_CHN_DTCT_CONT_PARTITION					IS '탐지컨텐츠';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_cont_id	IS '변화탐지콘텐츠ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_mst_id	IS '변화탐지마스터ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.cprs_yr			IS '비교연도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.crtr_yr			IS '기준년도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_sno		IS '변화탐지순번';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.mpqd_no			IS '도곽번호';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_id		IS '변화탐지ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_objt_id	IS '변화탐지객체ID';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_polygon	IS '변화탐지폴리곤';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_sqms		IS '변화탐지면적';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_cd				IS '변화코드';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_json		IS '변화탐지JSON';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.chn_dtct_prob		IS '변화탐지정확도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.bf_cls_cd			IS '이전분류코드';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.bf_cls_prob		IS '이전분류정확도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.af_cls_cd			IS '이후분류코드';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.af_cls_prob		IS '이후분류정확도';
COMMENT ON COLUMN TB_CDI_CHN_DTCT_CONT_PARTITION.crt_dt				IS '생성일시';

-- CREATE TABLE TB_CDI_CHN_DTCT_CONT_PARTITION_1 PARTITION OF TB_CDI_CHN_DTCT_CONT_PARTITION FOR VALUES IN ((1));
