import axios from 'axios';
import { ApiCode, ApiResponse, type ApiResponseDTO } from '../../../common/dto/api.response.dto';
import type { DtoLrmMast } from '../dto/dto.lrm.mast';

export const apisLrm = {

    urlBase: '/api/kcd/cdi' as const,

    // ====================================================================================================

    lrmMastSelect: async (apiServer: string, sub: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            console.log('apiServer not defined in lrmMastSelect');
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm/mast`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get lrmMast data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching lrmMast data');
        }
    },

    // ====================================================================================================

    lrmMastUpsert: async (apiServer: string, sub: string, item: DtoLrmMast): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm/mast`;
            const response = await axios.post(url, item);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to upsert lrmMast data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while upserting lrmMast data');
        }
    },

    // ====================================================================================================

    lrmMastDelete: async (apiServer: string, sub: string, lrmSyncYmd: string, delYn: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm/mast/${lrmSyncYmd}/delete/${delYn}`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to delete lrmMast data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while deleting lrmMast data');
        }
    },

    // ====================================================================================================

    lrmMastRemove: async (apiServer: string, sub: string, lrmSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm/mast/${lrmSyncYmd}/remove`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to remove lrmMast data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while removing lrmMast data');
        }
    },

    // ====================================================================================================
    // ====================================================================================================

    lrmContCount: async (apiServer: string, sub: string, lrmSyncYmd: string): Promise<ApiResponseDTO<number>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<number>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm${!lrmSyncYmd ? "" : ('/' + lrmSyncYmd)}/count`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get lrmCont from API:', error);
            return ApiResponse.failure<number>(ApiCode.CODE.ERROR, 'error occurred while fetching lrmCont data');
        }
    },

    // ====================================================================================================

    lrmContSelect: async (apiServer: string, sub: string, lrmSyncYmd: string, pageIndex: number, pageSize: number): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm${!lrmSyncYmd ? "" : ('/' + lrmSyncYmd)}?pageIndex=${pageIndex}&pageSize=${pageSize}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get lrmCont from API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching lrmCont data');
        }
    },

    lrmContRemove: async (apiServer: string, sub: string, lrmSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm/cont${!lrmSyncYmd ? "" : ('/' + lrmSyncYmd)}/remove`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to remove lrmCont data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while removing lrmCont data');
        }
    },

    // ====================================================================================================

    lrmContInsertBulk: async (apiServer: string, sub: string, lrmSyncYmd: string, pathNm: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/${sub}/lrm${!lrmSyncYmd ? "" : ('/' + lrmSyncYmd)}/bulk-insert`;
            const response = await axios.post(url, { pathNm });
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to bulk insert lrmCont data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while bulk inserting lrmCont data');
        }
    },

    // ====================================================================================================

    lrmContSyncFrom: async (apiServer: string, lrmSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/chn/lrm/${lrmSyncYmd}/sync-from`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to sync-from lrmCont data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while sync-from lrmCont data');
        }
    },

    // ====================================================================================================

    lrmContSyncFromBySelect: async (apiServer: string, lrmSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/chn/lrm/${lrmSyncYmd}/sync-from-by-select`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to sync-from-by-select lrmCont data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while sync-from-by-select lrmCont data');
        }
    },

    // ====================================================================================================

    lrmContSyncInto: async (apiServer: string, lrmSyncYmd: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisLrm.urlBase}/chn/lrm/${lrmSyncYmd}/sync-into`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to sync-into lrmCont data API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while sync-into lrmCont data');
        }
    },

    // ====================================================================================================

}