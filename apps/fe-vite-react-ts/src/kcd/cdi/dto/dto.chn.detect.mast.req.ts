export interface DtoChnDetectMastReq {
    cprsYr?: string | number;           // 비교년도 2023
    crtrYr?: string | number;           // 기준년도 2024
    chnDtctSno?: string | number;       // 차수 (1 | 2 | ...)
    chnDtctId?: string | number;        // 탐지아이디. UUID를 기반으로 '-'를 제거하고 대문자/숫자로 구성
    pathNm?: string;                    // 탐지결과 절대경로명 /kamco_nas/export/{chnDtctId}
    reqEpno: string;                    // 사원번호
    reqIp: string;                      // 사원아이피
}
