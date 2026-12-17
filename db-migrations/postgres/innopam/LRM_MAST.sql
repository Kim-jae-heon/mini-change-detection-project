CREATE TABLE public.LRM_MAST (
	lrm_sync_ymd	VARCHAR(8)			UNIQUE	NOT NULL,
	cnt				NUMERIC(10)						NULL,
	sync_status		VARCHAR(20)						NULL,
	crt_dt 			TIMESTAMP					NOT NULL,
	del_yn 			VARCHAR(1) 					NOT NULL DEFAULT 'N'::character varying,
	CONSTRAINT pk_LRM_MAST							PRIMARY KEY (lrm_sync_ymd)
);

COMMENT ON TABLE  public.LRM_MAST 					IS '지적도마스터';
COMMENT ON COLUMN public.LRM_MAST.lrm_sync_ymd		IS '지적도동기화일자';
COMMENT ON COLUMN public.LRM_MAST.cnt				IS '건수';
COMMENT ON COLUMN public.LRM_MAST.sync_status		IS '동기화상태';
COMMENT ON COLUMN public.LRM_MAST.crt_dt			IS '생성일시';
COMMENT ON COLUMN public.LRM_MAST.del_yn			IS '삭제여부';

-- 동기화 진행률 추적 컬럼 (IF NOT EXISTS로 멱등성 보장)
ALTER TABLE public.LRM_MAST ADD COLUMN IF NOT EXISTS total_cnt   NUMERIC(10) NULL;
ALTER TABLE public.LRM_MAST ADD COLUMN IF NOT EXISTS synced_cnt  NUMERIC(10) NULL;
ALTER TABLE public.LRM_MAST ADD COLUMN IF NOT EXISTS est_end_dt  TIMESTAMP   NULL;

COMMENT ON COLUMN public.LRM_MAST.total_cnt		IS '동기화대상총건수';
COMMENT ON COLUMN public.LRM_MAST.synced_cnt		IS '동기화완료건수';
COMMENT ON COLUMN public.LRM_MAST.est_end_dt		IS '예상완료시간';
