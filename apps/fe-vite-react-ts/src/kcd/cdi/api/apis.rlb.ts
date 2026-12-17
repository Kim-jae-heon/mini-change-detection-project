import axios from 'axios';
import { ApiCode, ApiResponse, type ApiResponseDTO } from '../../../common/dto/api.response.dto';

export const apisRlb = {

    urlBase: '/api/kcd/cdi' as const,

    // ====================================================================================================

    rlbChnDetectListCount: async (apiServer: string, sub: string, pnuSyncYmd?: string, chgYn?: string): Promise<ApiResponseDTO<number>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<number>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/${sub}/rlbChnDetectList${pnuSyncYmd ? ('/' + pnuSyncYmd) : ''}/count?chgYn=${chgYn || ''}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get RLB_CHN_DETECT_LIST count API:', error);
            return ApiResponse.failure<number>(ApiCode.CODE.ERROR, 'error occurred while fetching RLB_CHN_DETECT_LIST count');
        }
    },

    rlbChnDetectListSelect: async (apiServer: string, sub: string, pnuSyncYmd: string, pageIndex: number, pageSize: number, chgYn?: string): Promise<ApiResponseDTO<null>> => {

        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/${sub}/rlbChnDetectList${pnuSyncYmd ? ('/' + pnuSyncYmd) : ''}?pageIndex=${pageIndex}&pageSize=${pageSize}&chgYn=${chgYn || ''}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get base data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching base data');
        }
    },

    rlbChnDetectListBuildChn: async (apiServer: string, sub: string, pnuSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/${sub}/rlbChnDetectList${pnuSyncYmd ? ('/' + pnuSyncYmd) : ''}/build`;
            const params = {
                pnuSyncYmd: pnuSyncYmd || '',
                reqEpno: '123456',
                reqIp: '127.0.0.1'
            };
            const response = await axios.post(url, params);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to build chn data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while building chn data');
        }
    },

    rlbChnDetectListSync: async (apiServer: string, sub: string, pnuSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/${sub}/rlbChnDetectList${pnuSyncYmd ? ('/' + pnuSyncYmd) : ''}/sync`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to put detect list data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while putting detect list data');
        }
    },

    // ====================================================================================================

    rlbChnDetectTotalSelect: async (apiServer: string, sub: string, chnDtctMstId: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/${sub}/rlbChnDetectTotal/${chnDtctMstId}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get base data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching base data');
        }
    },

    rlbChnDetectTotalSync: async (apiServer: string, sub: string, chnDtctMstId: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/${sub}/rlbChnDetectTotal/${chnDtctMstId}/sync`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to put detect total data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while putting detect total data');
        }
    },

    // ====================================================================================================

    rlbDtctSyncFromOracle: async (apiServer: string, chnDtctId: string): Promise<ApiResponseDTO<any[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any[]>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/rlb/dtct/${chnDtctId}`;
            const response = await axios.get(url);
            return response.data;
        } catch (error) {
            console.error('Failed to sync rlb dtct from oracle API:', error);
            return ApiResponse.failure<any[]>(ApiCode.CODE.ERROR, 'error occurred while syncing rlb dtct from oracle');
        }
    },

    rlbObjtSyncFromOracle: async (apiServer: string, chnDtctObjtId: string): Promise<ApiResponseDTO<any>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/rlb/objt/${chnDtctObjtId}`;
            const response = await axios.get(url);
            return response.data;
        } catch (error) {
            console.error('Failed to sync rlb objt from oracle API:', error);
            return ApiResponse.failure<any>(ApiCode.CODE.ERROR, 'error occurred while syncing rlb objt from oracle');
        }
    },

    rlbObjtUpdateLblYn: async (apiServer: string, chnDtctObjtId: string, lblYn: string, params?: { reqEpno?: string, reqIp?: string }): Promise<ApiResponseDTO<any>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/rlb/objt/${chnDtctObjtId}/lbl/${lblYn}`;
            const body = {
                ...params,
                reqEpno: params?.reqEpno || '123456',
                reqIp: params?.reqIp || '127.0.0.1',
            };
            const response = await axios.post(url, body);
            return response.data;
        } catch (error) {
            console.error('Failed to update rlb objt lblYn API:', error);
            return ApiResponse.failure<any>(ApiCode.CODE.ERROR, 'error occurred while updating rlb objt lblYn');
        }
    },

    rlbObjtUpdateStbltYn: async (apiServer: string, chnDtctObjtId: string, stbltYn: string, params?: {
        incyCd?: string,
        incyRsnCont?: string,
        reqEpno?: string,
        reqIp?: string,
        pnu?: string,
        cprsYr?: string,
        crtrYr?: string,
        chnDtctSno?: number,
        chnDtctMstId?: number,
        [key: string]: any
    }): Promise<ApiResponseDTO<any>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any>();
        }
        try {
            const url = `${apiServer}${apisRlb.urlBase}/rlb/objt/${chnDtctObjtId}/stblt/${stbltYn}`;
            const body = {
                ...params,
                reqEpno: params?.reqEpno || '123456',
                reqIp: params?.reqIp || '127.0.0.1',
            };
            const response = await axios.post(url, body);
            return response.data;
        } catch (error) {
            console.error('Failed to update rlb objt stbltYn API:', error);
            return ApiResponse.failure<any>(ApiCode.CODE.ERROR, 'error occurred while updating rlb objt stbltYn');
        }
    },

    // ====================================================================================================

}