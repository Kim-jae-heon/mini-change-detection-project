-- public.national_wide_area definition

-- Drop table

-- DROP TABLE public.national_wide_area;
-- 전국 5000:1 도엽 경계
create sequence public.tb_cdi_ntnw_mpqd_id_seq
increment by 1
start with 1
minvalue 1
maxvalue 2147483647
cache 1;

CREATE TABLE public.tb_cdi_ntnw_mpqd (
	id int4 DEFAULT nextval('tb_cdi_ntnw_mpqd_id_seq'::regclass) NOT NULL,
	geom public.geometry(polygon, 5186) NULL,
	fid int8 NULL,
	mpqd_no varchar(12) NULL,
	mpqd_nm varchar(100) NULL
);

CREATE INDEX idx_tb_cdi_ntnw_mpqd_geom
ON public.tb_cdi_ntnw_mpqd USING GIST (geom);