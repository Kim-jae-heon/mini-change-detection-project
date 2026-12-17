CREATE TABLE public.LRM_CODE (
	sido_cd			VARCHAR(2)						NOT	NULL,
	sido_nm			VARCHAR(10)							NULL,
	sgg_cd			VARCHAR(5)						NOT	NULL,
	sgg_nm			VARCHAR(20)							NULL,
	CONSTRAINT pk_LRM_CODE								PRIMARY KEY (sido_cd, sgg_cd)
);

COMMENT ON TABLE  public.LRM_CODE 					IS '지적도코드';
COMMENT ON COLUMN public.LRM_CODE.sido_cd			IS '시도코드';
COMMENT ON COLUMN public.LRM_CODE.sido_nm			IS '시도명';
COMMENT ON COLUMN public.LRM_CODE.sgg_cd			IS '시군구코드';
COMMENT ON COLUMN public.LRM_CODE.sgg_nm			IS '시군구명';
