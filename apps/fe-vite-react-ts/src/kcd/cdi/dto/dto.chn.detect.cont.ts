export interface DtoChnDetectCont {
    chnDtctMstId?: string;              // 탐지콘텐츠아이디
    chnDtctContId?: string;             // 탐지마스타아이디
    cprsYr?: string | number;           // 비교년도 2023
    crtrYr?: string | number;           // 기준년도 2024
    chnDtctSno?: string | number;       // 차수 (1 | 2 | ...)
    mpqdNo?: string;                    // 도엽번호
    chnDtctId?: string;                 // 탐지아이디. UUID를 기반으로 '-'를 제거하고 대문자/숫자로 구성
    chnDtctObjtId?: string;             // 탐지객체아이디. UUID를 기반으로 '-'를 제거하고 대문자/숫자로 구성
    chnDtctPolygon?: string;            // 탐지객체폴리곤
    chnDtctSqms?: string;               // 탐지객체면적
    chnCd?: string;                     // 변화코드
    chnDtctJson?: string;               // 변화탐지JSON
    chnDtctProb?: string | number;      // 변화탐지정확도
    bfClsCd?: string;                   // 이전부류코드
    bfClsProb?: string | number;        // 이전분류정확도
    afClsCd?: string;                   // 이후분류코드
    afClsProb?: string | number;        // 이후분류정확도
    pnus?: string;                      // PNUs as comma-separated string
    pnuList?: string[];                 // PNUs as array
    crtDt?: string;                     // 생성일시
    crtEpno?: string;                   // 생성사원번호
    crtIp?: string;                     // 생성사원아이피
    delYn?: string;                     // 삭제여부
    //
    reqEpno: string;                    // 요청사원번호
    reqIp: string;                      // 요청사원아이피
}
