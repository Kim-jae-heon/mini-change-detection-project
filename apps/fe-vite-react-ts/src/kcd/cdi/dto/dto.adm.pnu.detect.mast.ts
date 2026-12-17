export interface DtoAdmPnuDetectMast {
    admDtctMstId: string;
    xlsxPthNm?: string;
    excnStep?: string;
    rmk?: string;
    crtDt: string;
    cprsYr: string | number | undefined;
    crtrYr: string | number | undefined;
    reqEpno: string;
    reqIp: string;
    crtEpno: string;
    crtIp: string;
    excnPgrt: number | string;
}
