-- 학습 정보 시딩
INSERT INTO kcmco_cds.public.tb_map_sheet_learn (id, uid, learn_nm)
VALUES (1003, 'D5E46F60FC40B1A8BE0CD1F3547AA65', '2026_변화탐지_모델');

-- 추론 마스터 시딩
INSERT INTO kcmco_cds.public.tb_map_sheet_anal_inference (anal_uid, learn_id, anal_nm)
VALUES (2003, 1003, '분기별 정기 추론');

-- 분석 데이터 매핑 시딩
INSERT INTO kcmco_cds.public.tb_map_sheet_anal_data_inference (data_uid, anal_uid, data_nm)
VALUES (3003, 2003, '원격탐사_분석_결과물');

-- 인퍼런스 지오메트리 시딩 (요청하신 result_uid 반영)
INSERT INTO kcmco_cds.public.tb_map_sheet_anal_data_inference_geom (geo_uid, data_uid, result_uid)
VALUES 
    (4003, 3003, 'C38F82F070724AF1ABBAD7C0104C0643'),
    (4004, 3003, '550B98A0AA514BF385340DAD2E21B399');