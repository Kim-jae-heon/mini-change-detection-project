export interface DtoRlbChnDetectList {
    pnuDtctId?: string;         // PNU코드탐지ID
    pnu?: string;               // PNU코드
    lrmSyncYmd?: string;        // 지적도동기화일자
    pnuSyncYmd?: string;        // PNU코드동기화일자
    mpqdNNo?: string;           // 도곽번호
    cprsYr?: string;            // 가쥰년도
    crtrYr?: string;            // 비교년도
    chnDtctSno?: string;        // 변화탐지순번
    chnDtctId?: string;         // 변화탐지ID
    chnDtctMstId?: string;      // 변화탐지마스터ID
    chnDtctObjtId?: string;     // 변화탐지객체ID
    chnDtctContId?: string;     // 변화탐지컨텐츠ID
    chnCd?: string;             // 변화코드
    chnDtctProb?: string;       // 변화탐지정확도
    bfClsCd?: string;           // 이전전분류코드
    bfClsProb?: string;         // 이전전분류정확도
    afClsCd?: string;           // 이후전분류코드
    afClsProb?: string;         // 이후전분류정확도
    pnuSqms?: string;           // PNU면적
    pnuDtctSqms?: string;       // PNU탐지면적
    chnDtctSqms?: string;       // 변화탐지면적
    stbltYn?: string;           // 적합여부
    incyCd?: string;            // 부적합코드
    incyRsnCont?: string;       // 부적합사유내용
    chgYn?: string;             // 변경여부
    lblYn?: string;             // 라벨여부
    rsatctNo?: string;
    rmk?: string;
    crtDt?: string;
    crtEpno?: string;
    crtIp?: string;
    chgDt?: string;
    chgEpno?: string;
    chgIp?: string;
    delYn?: string;
}
