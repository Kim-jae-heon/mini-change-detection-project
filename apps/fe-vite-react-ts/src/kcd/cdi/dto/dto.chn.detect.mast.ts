interface ChnDetectMastExcnStep {
    srno?: string;                      // 일련번호
    chnDtctMstId?: string;              // 탐지마스터아이디
    excnStepCd?: string;                // 실행단계코드
    excnStep?: string;                  // 실행단계코드에 해당하는 영문명
    excnPgrt?: string;                  // 실행단계진행율
    excnEndDt?: string;                 // 실행단계종료시간
    errCd?: string;                     // 오류코드
    errMsg?: string;                    // 오류메세지
    crtDt?: string;                     // 실행단계시작시간
}

export interface DtoChnDetectMast {
    chnDtctMstId?: string;              // 탐지마스터아이디
    cprsYr?: string | number;           // 비교년도 2023
    crtrYr?: string | number;           // 기준년도 2024
    chnDtctSno?: string | number;       // 차수 (1 | 2 | ...)
    chnDtctId?: string | number;        // 탐지아이디. UUID를 기반으로 '-'를 제거하고 대문자/숫자로 구성
    chnDtctCnt?: string | number;       // 탐지객체개수
    pnuMpngCnt?: string | number;       // PNU매핑개수
    lrmSyncYmd?: string;                // 지적도일자
    pathNm?: string;                    // 탐지결과 절대경로명 /kamco_nas/export/{chnDtctId}
    excnList?: ChnDetectMastExcnStep[]; // 등록진행상태히스토리 (최근것부터 DESC)
    excnStepCd?: string;                // 실행단계코드
    excnStep?: string;                  // 실행단계코드에 해당하는 영문명
    excnPgrt?: string;                  // 실행단계진행율
    excnBngnDt?: string;                // 실행단계시작시간
    excnEndDt?: string;                 // 실행단계종료시간
    rmk?: string;                       // 비고
    crtDt?: string;                     // 생성일시
    crtEpno?: string;                   // 생성사원번호
    crtIp?: string;                     // 생성사원아이피
    chgDt?: string;                     // 변경일시
    chgEpno?: string;                   // 변경사원번호
    chgIp?: string;                     // 변경사원아이피
    delYn?: string;                     // 삭제여부
    //
    reqEpno: string;                    // 요청사원번호
    reqIp: string;                      // 요청사원어이피
    // front에서만 사용하는 속성. cprsYr와 crtrYr을 묶은 값
    pairYrs?: string;                   // 비교-기준 년도로 묶인 값
}
