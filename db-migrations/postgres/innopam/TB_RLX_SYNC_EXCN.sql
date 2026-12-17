CREATE TABLE TB_RLX_SYNC_EXCN (
	srno				BIGSERIAL				NOT	NULL,
	sync_cd				VARCHAR(2)				NOT	NULL,
	excn_step_cd		VARCHAR(6)				NOT	NULL,
	excn_step			VARCHAR(10)				NOT	NULL,
	excn_pgrt			NUMERIC(3)					NULL,
	excn_end_dt			TIMESTAMP					NULL,
	err_cd				VARCHAR(2)					NULL,
	err_msg				VARCHAR(1000)				NULL,
	crt_dt				TIMESTAMP				NOT	NULL,
	CONSTRAINT pk_TB_RLX_SYNC_EXCN					PRIMARY KEY (srno)
);

COMMENT ON TABLE  TB_RLX_SYNC_EXCN					IS '동기화실행';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.srno				IS '일련번호';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.sync_cd			IS '동기화코드';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.excn_step_cd		IS '실행단계코드';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.excn_step		IS '실행단계';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.excn_pgrt		IS '실행진행률';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.excn_end_dt		IS '실행종료일시';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.err_cd			IS '오류코드';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.err_msg			IS '오류메시지';
COMMENT ON COLUMN TB_RLX_SYNC_EXCN.crt_dt			IS '생성일시';