import axios from 'axios';
import { ApiCode, ApiResponse, type ApiResponseDTO } from '../../../common/dto/api.response.dto';
import type { DtoChnDetectMast } from '../dto/dto.chn.detect.mast';

export const apisChn = {

    urlBase: '/api/kcd/cdi' as const,

    // ====================================================================================================

    chnDetectMastSelect: async (apiServer: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/list`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to select detect mast API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching detect mast data');
        }
    },

    chnDetectMastGet: async (apiServer: string, chnDtctMstId: string): Promise<ApiResponseDTO<DtoChnDetectMast>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<DtoChnDetectMast>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/list/${chnDtctMstId}`;
            const response = await axios.get(url);
            const data = await response.data;
            if (data.result && data.result.length > 0) {
                return ApiResponse.success<DtoChnDetectMast>(data.result[0]);
            }
        } catch (error) {
            console.error('Failed to select detect mast API:', error);
            return ApiResponse.failure<DtoChnDetectMast>(ApiCode.CODE.ERROR, 'error occurred while fetching detect mast data');
        }
        return ApiResponse.failure<DtoChnDetectMast>(ApiCode.CODE.ERROR, 'detect mast data not found');
    },

    chnDetectMastRegist: async (apiServer: string, dto: DtoChnDetectMast): Promise<ApiResponseDTO<DtoChnDetectMast>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<DtoChnDetectMast>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/regist`;
            const response = await axios.post(url, dto);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to regist detect mast API:', error);
            return ApiResponse.failure<DtoChnDetectMast>(ApiCode.CODE.ERROR, 'error occurred while registering detect mast data');
        }
    },

    chnDetectMastDelete: async (apiServer: string, chnDtctMstId: string, delYn: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/list/${chnDtctMstId}/delete/${delYn}`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to delete detect mast API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while deleting detect mast data');
        }
    },

    chnDetectMastRemove: async (apiServer: string, dto: DtoChnDetectMast): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/remove`;
            const response = await axios.post(url, dto);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to remove detect mast API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while removing detect mast data');
        }
    },

    chnDetectMastActionExcnStep: async (apiServer: string, chnDtctMstId: string, excnStepCd: number): Promise<ApiResponseDTO<DtoChnDetectMast>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<DtoChnDetectMast>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/action/excn/step`;
            const params = {
                chnDtctMstId,
                excnStepCd,
                reqEpno: '123456',
                reqIp: '127.0.0.1'
            };
            const response = await axios.post(url, params);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to action excn step detect mast API:', error);
            return ApiResponse.failure<DtoChnDetectMast>(ApiCode.CODE.ERROR, 'error occurred while performing excn step action on detect mast data');
        }
    },

    chnDetectMastProcessNatPropChange: async (apiServer: string, chnDtctMstId: string): Promise<ApiResponseDTO<number>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<number>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/mast/process/nat-prop-change`;
            const params = {
                chnDtctMstId,
                reqEpno: '123456',
                reqIp: '127.0.0.1'
            };
            const response = await axios.post(url, params);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to process nat prop change detect mast API:', error);
            return ApiResponse.failure<number>(ApiCode.CODE.ERROR, 'error occurred while processing nat prop change detect mast data');
        }
    },

    // ====================================================================================================
    // ====================================================================================================

    chnDetectContSelect: async (apiServer: string, chnDtctMstId: string, pageIndex: number, pageSize: number): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/cont/list/${chnDtctMstId}?pageIndex=${pageIndex}&pageSize=${pageSize}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to select detect cont API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching detect cont data');
        }
    },

    chnDetectContSelectIncludePnu: async (apiServer: string, chnDtctMstId: string, pageIndex: number, pageSize: number): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/cont-pnu/list/${chnDtctMstId}?pageIndex=${pageIndex}&pageSize=${pageSize}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to select detect cont API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching detect cont data');
        }
    },

    chnDetectContSelectByYearSno: async (apiServer: string, cprsYr: string, crtrYr: string, chnDtctSno: string, chnDtctObjtId?: string, pageIndex?: number, pageSize?: number): Promise<ApiResponseDTO<any[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any[]>();
        }
        try {
            let url = `${apiServer}${apisChn.urlBase}/chn/cont/${cprsYr}/${crtrYr}/${chnDtctSno}`;
            if (chnDtctObjtId) {
                url += `/objt/${chnDtctObjtId}`;
            }
            url += `?pageIndex=${pageIndex || 0}&pageSize=${pageSize || 10}`;
            const response = await axios.get(url);
            return response.data;
        } catch (error) {
            console.error('Failed to select detect cont by year/sno API:', error);
            return ApiResponse.failure<any[]>(ApiCode.CODE.ERROR, 'error occurred while fetching detect cont data');
        }
    },

    chnDetectContSelectByPnu: async (apiServer: string, chnDtctMstId: string, pnu: string): Promise<ApiResponseDTO<null>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<null>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/chn/cont/list/${chnDtctMstId}/pnu/${pnu}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to select detect cont API:', error);
            return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching detect cont data');
        }
    },

    // ====================================================================================================
    // ====================================================================================================

    pnuDetectMpngSelect: async (apiServer: string, chnDtctMstId: string, chnDtctContId?: string, pageIndex?: number, pageSize?: number): Promise<ApiResponseDTO<any[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any[]>();
        }
        try {
            if (chnDtctContId === undefined) {
                const url = `${apiServer}${apisChn.urlBase}/chn/pnu/mpng/list/${chnDtctMstId}?pageIndex=${pageIndex}&pageSize=${pageSize}`;
                const response = await axios.get(url);
                return response.data;
            }
            const url = `${apiServer}${apisChn.urlBase}/chn/pnu/${chnDtctMstId}/cont/${chnDtctContId}`;
            const response = await axios.get(url);
            return response.data;
        } catch (error) {
            console.error('Failed to select pnu mpng API:', error);
            return ApiResponse.failure<any[]>(ApiCode.CODE.ERROR, 'error occurred while fetching pnu mpng data');
        }
    },

    pnuDetectMpngSelectByYearSno: async (apiServer: string, cprsYr: string, crtrYr: string, chnDtctSno: string, chnDtctObjtId?: string): Promise<ApiResponseDTO<any[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any[]>();
        }
        try {
            let url = `${apiServer}${apisChn.urlBase}/chn/pnu/${cprsYr}/${crtrYr}/${chnDtctSno}`;
            if (chnDtctObjtId) {
                url += `/objt/${chnDtctObjtId}`;
            }
            const response = await axios.get(url);
            return response.data;
        } catch (error) {
            console.error('Failed to select pnu mpng by year/sno API:', error);
            return ApiResponse.failure<any[]>(ApiCode.CODE.ERROR, 'error occurred while fetching pnu mpng data');
        }
    },

    pnuDetectMpngSelectByUuid: async (apiServer: string, chnDtctId: string, chnDtctObjtId?: string): Promise<ApiResponseDTO<any[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<any[]>();
        }
        try {
            let url = `${apiServer}${apisChn.urlBase}/chn/pnu/${chnDtctId}`;
            if (chnDtctObjtId) {
                url += `/objt/${chnDtctObjtId}`;
            }
            const response = await axios.get(url);
            return response.data;
        } catch (error) {
            console.error('Failed to select pnu mpng by uuid API:', error);
            return ApiResponse.failure<any[]>(ApiCode.CODE.ERROR, 'error occurred while fetching pnu mpng data');
        }
    },

    // ====================================================================================================
    // ====================================================================================================

    // rlbChnDetectListSelect: async (apiServer: string): Promise<ApiResponseDTO<null>> => {
    //     if (!apiServer) {
    //         return ApiResponse.failureApiServer<null>();
    //     }
    //     try {
    //         const url = `${apiServer}${apisChn.urlBase}/chn/rlbChnDetectList`;
    //         const response = await axios.get(url);
    //         const data = await response.data;
    //         return data;
    //     } catch (error) {
    //         console.error('Failed to select rlbChnDetectList API:', error);
    //         return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching rlbChnDetectList data');
    //     }
    // },

    // rlbChnDetectTotalSelect: async (apiServer: string): Promise<ApiResponseDTO<null>> => {
    //     if (!apiServer) {
    //         return ApiResponse.failureApiServer<null>();
    //     }
    //     try {
    //         const url = `${apiServer}${apisChn.urlBase}/chn/rlbChnDetectTotal`;
    //         const response = await axios.get(url);
    //         const data = await response.data;
    //         return data;
    //     } catch (error) {
    //         console.error('Failed to select rlbChnDetectTotal API:', error);
    //         return ApiResponse.failure<null>(ApiCode.CODE.ERROR, 'error occurred while fetching rlbChnDetectTotal data');
    //     }
    // },

    // ====================================================================================================
    // ====================================================================================================

    kamcoNfsDatasetExport: async (apiServer: string): Promise<ApiResponseDTO<string[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<string[]>();
        }
        try {
            const url = `${apiServer}${apisChn.urlBase}/kamco-nfs/dataset/export`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error('Failed to get directories of kamco-nfs/dataset/export API:', error);
            return ApiResponse.failure<string[]>(ApiCode.CODE.ERROR, 'error occurred while get directories of kamco-nfs/dataset/export');
        }
    },

    // ====================================================================================================
    // ====================================================================================================

}