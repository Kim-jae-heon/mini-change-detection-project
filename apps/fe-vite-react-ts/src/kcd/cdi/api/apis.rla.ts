import axios from 'axios';
import { ApiCode, ApiResponse, type ApiResponseDTO } from '../../../common/dto/api.response.dto';

export const apisRla = {

    urlBase: '/api/kcd/cdi' as const,

    // ====================================================================================================

    rlaLdgrBasCount: async (apiServer: string, sub: string): Promise<ApiResponseDTO<number>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<number>();
        }
        try {
            const url = `${apiServer}${apisRla.urlBase}/${sub}/rlaLdgrBas/count`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get RLA_LDGR_BAS count API:', error);
            return ApiResponse.failure<number>(ApiCode.CODE.ERROR, 'error occurred while fetching RLA_LDGR_BAS count');
        }
    },

    rlaLdgrBasSelect: async (apiServer: string, sub: string, pageIndex: number, pageSize: number): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRla.urlBase}/${sub}/rlaLdgrBas?pageIndex=${pageIndex}&pageSize=${pageSize}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get base data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching base data');
        }
    },

    rlaLdgrBasLoadFromData: async (apiServer: string, pathNm: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRla.urlBase}/ngnp/rlaLdgrBas/loadFromData`;
            const params = {
                pathNm: pathNm,
                reqEpno: 'e12345',
                reqIp: '127.0.0.1',
            }
            const response = await axios.post(url, params);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to load RLA_LDGR_BAS from data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while loading RLA_LDGR_BAS from data');
        }
    },

    rlaLdgrBasSync: async (apiServer: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisRla.urlBase}/chn/rlaLdgrBas/sync`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to sync RLA_LDGR_BAS from Oracle API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while syncing RLA_LDGR_BAS from Oracle');
        }
    },

    // ====================================================================================================

}