CREATE TABLE TB_CDI_CODE (
	srno			SERIAL						NOT NULL,
	cls				VARCHAR(20)					NOT NULL,
	code			VARCHAR(3)					NOT NULL,
	code_id			VARCHAR(20)					NOT NULL,
	code_nm			VARCHAR(50)						NULL,
	code_en			VARCHAR(50)						NULL,
	rmk				VARCHAR(5000)					NULL,
	crt_dt			TIMESTAMP					NOT NULL,
	crt_epno		VARCHAR(6)					NOT NULL,
	crt_ip			VARCHAR(15)					NOT NULL,
	CONSTRAINT pk_TB_CDI_CODE 						PRIMARY KEY (srno)
);

COMMENT ON TABLE  TB_CDI_CODE 				IS 'CDI코드';
COMMENT ON COLUMN TB_CDI_CODE.srno 			IS '일련번호';
COMMENT ON COLUMN TB_CDI_CODE.cls 			IS '분류';
COMMENT ON COLUMN TB_CDI_CODE.code 			IS '코드';
COMMENT ON COLUMN TB_CDI_CODE.code_id		IS '코드ID';
COMMENT ON COLUMN TB_CDI_CODE.code_nm		IS '코드명';
COMMENT ON COLUMN TB_CDI_CODE.code_en		IS '코드명(영문)';
COMMENT ON COLUMN TB_CDI_CODE.rmk 			IS '설명';
COMMENT ON COLUMN TB_CDI_CODE.crt_dt		IS '생성일시';
COMMENT ON COLUMN TB_CDI_CODE.crt_epno		IS '생성사원번호';
COMMENT ON COLUMN TB_CDI_CODE.crt_ip		IS '생성IP';

INSERT INTO TB_CDI_CODE (cls, code, code_id, code_nm, code_en, rmk, crt_dt, crt_epno, crt_ip) VALUES
('ChnDetectCd', '0', 'no_change', '변화없음', NULL, NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectCd', '1', 'chn_class', '분류변화', NULL, NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectCd', '2', 'chn_area',  '면적변화', NULL, NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectCd', '3', 'cant_dtct', '검출불가', NULL, NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectCd', '4', 'fail_dtct', '탐지실패', NULL, NULL, NOW(), '000000', '127.0.0.1');

INSERT INTO TB_CDI_CODE (cls, code, code_id, code_nm, code_en, rmk, crt_dt, crt_epno, crt_ip) VALUES
('ChnDetectClsCd', '010', 'road', 		'도로(ROAD)',				'ROAD',			NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '020', 'building', 	'건물(BUILDING)',			'BUILDING',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '030', 'greenhouse', '비닐하우스(GREENHOUSE)',	'GREENHOUSE',	NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '040', 'field', 		'논/밭(FIELD)/밭',			'FIELD',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '050', 'orchard', 	'과수원(ORCHARD)',			'ORCHARD',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '060', 'grass', 		'초지(GRASS)',				'GRASS',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '070', 'forest', 	'숲(FOREST)',				'FOREST',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '080', 'water', 		'물(WATER)',				'WATER',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '090', 'stone', 		'모래/자갈(STONE)/자갈',	'STONE',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '100', 'waste', 		'적치물(WASTE)',			'WASTE',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '110', 'container', 	'컨테이너(CONTAINER)',		'CONTAINER',	NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '120', 'land', 		'일반토지(LAND)',			'LAND',			NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '130', 'solar', 		'태양광(SOLAR)',			'SOLAR',		NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '140', 'tank', 		'물탱크(TANK)',				'TANK',			NULL, NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '150', 'NDC', 		'미분류(NDC)',				'NDC',			'Not-defined-class', NOW(), '000000', '127.0.0.1'),
('ChnDetectClsCd', '160', 'etc', 		'기타(ETC)',				'ETC',			'여러 개의 클래스가 조합되어 검출된 경우', NOW(), '000000', '127.0.0.1');
