export interface DtoAdmDetectMastExcn {
    srno?: string;               // 일련번호
    admDtctMstId?: string;       // 행정재산탐지마스터아이디
    excnStepCd?: string;         // 실행단계코드
    excnStep?: string;           // 실행단계 (문자열 ID)
    excnPgrt?: string;           // 실행단계진행율
    excnEndDt?: string;          // 실행단계종료시간
    errCd?: string;              // 오류코드
    errMsg?: string;             // 오류메세지
    crtDt?: string;              // 생성일시(시작시간)
}
