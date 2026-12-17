export interface DtoPnuDetectMpng {
    pnuDtctId?: string;         // PNU코드탐지ID
    lrmSyncYmd?: string;        // 지적도동기화일자
    pnu?: string;               // PNU코드
    pnuSqms?: string    ;       // PNU면적
    pnuDtctSqms?: string;       // PNU탐지면적
    chnDtctSqms?: string;       // 변화탐지면적
    chnDtctMstId?: string;      // 변화탐지마스터ID
    chnDtctContId?: string;     // 변화탐지컨텐츠ID
    chnDtctId?: string;         // 변화탐지ID
    chnDtctObjtId?: string;     // 변화탐지객체ID
    crtDt?: string;
}
