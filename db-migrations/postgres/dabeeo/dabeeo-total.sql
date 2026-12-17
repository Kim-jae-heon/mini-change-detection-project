/***********************************************************
 * 1. 테이블 및 시퀀스 생성 (DDL)
 ***********************************************************/

-- 시퀀스 생성
CREATE SEQUENCE IF NOT EXISTS public.tb_pnu_uid;

-- 1-1. 학습 정보 테이블
CREATE TABLE IF NOT EXISTS public.tb_map_sheet_learn (
    id int8 NOT NULL,
    uid varchar(255) NOT NULL,
    learn_nm varchar(255),
    CONSTRAINT PK_tb_map_sheet_learn PRIMARY KEY (id)
);

-- 1-2. 추론 마스터 테이블
CREATE TABLE IF NOT EXISTS public.tb_map_sheet_anal_inference (
    anal_uid int8 NOT NULL,
    learn_id int8,
    anal_nm varchar(255),
    CONSTRAINT PK_tb_map_sheet_anal_inference PRIMARY KEY (anal_uid),
    CONSTRAINT FK_ai_learn FOREIGN KEY (learn_id) REFERENCES public.tb_map_sheet_learn(id)
);

-- 1-3. 분석 데이터 매핑 테이블
CREATE TABLE IF NOT EXISTS public.tb_map_sheet_anal_data_inference (
    data_uid int8 NOT NULL,
    anal_uid int8,
    data_nm varchar(255),
    CONSTRAINT PK_tb_map_sheet_anal_data_inference PRIMARY KEY (data_uid),
    CONSTRAINT FK_di_anal FOREIGN KEY (anal_uid) REFERENCES public.tb_map_sheet_anal_inference(anal_uid)
);

-- 1-4. 인퍼런스 지오메트리 테이블
CREATE TABLE IF NOT EXISTS public.tb_map_sheet_anal_data_inference_geom (
    geo_uid int8 NOT NULL,
    data_uid int8,
    result_uid varchar(255),
    is_asset bool DEFAULT false NULL,
    CONSTRAINT PK_tb_map_sheet_anal_data_inference_geom PRIMARY KEY (geo_uid),
    CONSTRAINT FK_ig_data FOREIGN KEY (data_uid) REFERENCES public.tb_map_sheet_anal_data_inference(data_uid)
);

-- 1-5. 최종 PNU 정보 테이블 (코드에서 데이터 삽입할 대상)
CREATE TABLE IF NOT EXISTS public.tb_pnu (
    id int8 DEFAULT nextval('public.tb_pnu_uid'::regclass) NOT NULL,
    geo_uid int8 NOT NULL,
    pnu varchar(19) NULL,
    created_dttm timestamptz DEFAULT now() NULL,
    created_uid int8 NULL,
    del_yn bool DEFAULT false NULL,
    chn_dtct_objt_id varchar(255) NULL,
    CONSTRAINT "PK_tb_pnu" PRIMARY KEY (id),
    CONSTRAINT fk_tb_pnu_geo_uid FOREIGN KEY (geo_uid) REFERENCES public.tb_map_sheet_anal_data_inference_geom(geo_uid)
);


/***********************************************************
 * 2. 부모 테이블 기초 데이터 시딩 (DML)
 ***********************************************************/

-- 학습 정보 시딩
INSERT INTO public.tb_map_sheet_learn (id, uid, learn_nm)
VALUES (1025, 'D5E46F60FC40B1A8BE0CD1F3547AA649', '2026_변화탐지_모델')
ON CONFLICT DO NOTHING;

-- 추론 마스터 시딩
INSERT INTO public.tb_map_sheet_anal_inference (anal_uid, learn_id, anal_nm)
VALUES (2025, 1025, '분기별 정기 추론')
ON CONFLICT DO NOTHING;

-- 분석 데이터 매핑 시딩
INSERT INTO public.tb_map_sheet_anal_data_inference (data_uid, anal_uid, data_nm)
VALUES (3025, 2025, '원격탐사_분석_결과물')
ON CONFLICT DO NOTHING;

-- 인퍼런스 지오메트리 시딩 (요청하신 result_uid 반영)
INSERT INTO public.tb_map_sheet_anal_data_inference_geom (geo_uid, data_uid, result_uid)
VALUES
    (4025, 3025, 'C38F82F070724AF1ABBAD7C0104C0643'),
    (4026, 3025, '550B98A0AA514BF385340DAD2E21B399')
ON CONFLICT DO NOTHING;

-- (참고 용도) 시나리오 조인 쿼리문
-- SELECT ig.geo_uid, ig.result_uid FROM tb_map_sheet_anal_data_inference_geom ig
-- JOIN tb_map_sheet_anal_data_inference di ON di.data_uid = ig.data_uid
-- JOIN tb_map_sheet_anal_inference ai ON di.anal_uid = ai.anal_uid
-- JOIN tb_map_sheet_learn sl ON sl.id = ai.learn_id
-- WHERE sl.uid = 'D5E46F60FC40B1A8BE0CD1F3547AA611';