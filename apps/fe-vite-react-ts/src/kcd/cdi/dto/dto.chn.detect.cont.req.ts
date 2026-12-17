export interface DtoChnDetectContReq {
    cprsYr?: string | number;           // 비교년도 2023
    crtrYr?: string | number;           // 기준년도 2024
    chnDtctSno?: string | number;       // 차수 (1 | 2 | ...)
    mpqdNo?: string;                    // 도엽번호
    chnDtctId?: string;                 // 탐지아이디. UUID를 기반으로 '-'를 제거하고 대문자/숫자로 구성
    chnDtctObjtId?: string;             // 탐지객체아이디. UUID를 기반으로 '-'를 제거하고 대문자/숫자로 구성
    reqEpno: string;                    // 사원번호
    reqIp: string;                      // 사원아이피
}
