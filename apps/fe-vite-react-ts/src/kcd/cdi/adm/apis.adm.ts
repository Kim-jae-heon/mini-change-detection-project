import axios from 'axios';
import {
    ApiCode,
    ApiResponse,
    type ApiResponseDTO,
} from "../../../common/dto/api.response.dto";
import type { DtoAdmDetectMastExcn } from '../dto/dto.adm.detect.mast.excn';
import type { DtoAdmPnuDetectMast } from "../dto/dto.adm.pnu.detect.mast";
import type { DtoAdmPnuDetectMpng } from "../dto/dto.adm.pnu.detect.mpng";
import type { DtoAdmUpload } from "../dto/dto.adm.upload";


import type { DtoChnDetectMast } from '../dto/dto.chn.detect.mast';

export const apisAdm = {
    urlBase: "/api/kcd/cdi" as const,

    // ====================================================================================================
    // [REMOVED] 엑셀 파일 직접 업로드 API — Oracle 직접 동기화로 대체
    // uploadExcel: async (
    //     apiServer: string,
    //     file: File,
    //     params: Partial<DtoAdmPnuDetectMast>,
    // ): Promise<
    //     ApiResponseDTO<{ admDtctMstId: string; list: DtoAdmUpload[] }>
    // > => {
    //     if (!apiServer) {
    //         return ApiResponse.failureApiServer<{
    //             admDtctMstId: string;
    //             list: DtoAdmUpload[];
    //         }>();
    //     }
    //     try {
    //         const formData = new FormData();
    //         formData.append("file", file);
    //         if (params) {
    //             Object.entries(params).forEach(([key, value]) => {
    //                 if (value !== undefined && value !== null) {
    //                     formData.append(key, String(value));
    //                 }
    //             });
    //         }
    //         const url = `${apiServer}${apisAdm.urlBase}/adm/upload/excel`;
    //         const response = await axios.post(url, formData, {
    //             headers: { "Content-Type": "multipart/form-data" },
    //         });
    //         const data = await response.data;
    //         return data;
    //     } catch (error) {
    //         console.error("Failed to upload excel API:", error);
    //         return ApiResponse.failure<{
    //             admDtctMstId: string;
    //             list: DtoAdmUpload[];
    //         }>(ApiCode.CODE.ERROR, "error occurred while uploading excel");
    //     }
    // },

    // Oracle에서 직접 PNU 등록 api
    registPnuFromOracle: async (
        apiServer: string,
        params: Partial<DtoAdmPnuDetectMast>,
    ): Promise<
        ApiResponseDTO<{ admDtctMstId: string; list: DtoAdmUpload[] }>
    > => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<{
                admDtctMstId: string;
                list: DtoAdmUpload[];
            }>();
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/adm/regist/oracle`;
            const response = await axios.post(url, params);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error("Failed to regist pnu from oracle API:", error);
            return ApiResponse.failure<{
                admDtctMstId: string;
                list: DtoAdmUpload[];
            }>(
                ApiCode.CODE.ERROR,
                "error occurred while registering pnu from oracle",
            );
        }
    },

    // 업로드 절차 진행중 연도 불러오는 api
    getCurrentExistYears: async (
        apiServer: string,
    ): Promise<ApiResponseDTO<DtoChnDetectMast[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<DtoChnDetectMast[]>();
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/chn/mast/list`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error("Failed to get current exist years API:", error);
            return ApiResponse.failure<DtoChnDetectMast[]>(
                ApiCode.CODE.ERROR,
                "error occurred while getting current exist years",
            );
        }
    },

    // 업로드 진행 후 ai 분석에 대한 진행도 api
    progressAdmDtctMst: async (
        apiServer: string,
        admDtctMstId: string,
    ): Promise<ApiResponseDTO<DtoAdmDetectMastExcn[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<DtoAdmDetectMastExcn[]>();
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/adm/excn/list/${admDtctMstId}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error("Failed to get progress adm dtct mst API:", error);
            return ApiResponse.failure<DtoAdmDetectMastExcn[]>(
                ApiCode.CODE.ERROR,
                "error occurred while getting progress adm dtct mst",
            );
        }
    },

    // 행정재산 목록 삭제 api
    deleteAdmDtctMst: async (
        apiServer: string,
        admDtctMstId: string,
    ): Promise<ApiResponseDTO<void>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<void>();
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/adm/delete/${admDtctMstId}`;
            const response = await axios.post(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error("Failed to delete adm dtct mst API:", error);
            return ApiResponse.failure<void>(
                ApiCode.CODE.ERROR,
                "error occurred while deleting adm dtct mst",
            );
        }
    },

    // [REMOVED] 탐지 실행 API — 현재 FE UI에서 미사용
    // runDetection: async (
    //     apiServer: string,
    //     params: { admDtctMstId: string; cprsYr: string; crtrYr: string },
    // ): Promise<ApiResponseDTO<{ list: DtoAdmPnuDetectMpng[] }>> => {
    //     if (!apiServer) {
    //         return ApiResponse.failureApiServer<{
    //             list: DtoAdmPnuDetectMpng[];
    //         }>();
    //     }
    //     try {
    //         const url = `${apiServer}${apisAdm.urlBase}/adm/detect/run`;
    //         const response = await axios.post(url, params);
    //         const data = await response.data;
    //         return data;
    //     } catch (error) {
    //         console.error("Failed to run detection API:", error);
    //         return ApiResponse.failure<{ list: DtoAdmPnuDetectMpng[] }>(
    //             ApiCode.CODE.ERROR,
    //             "error occurred while running detection",
    //         );
    //     }
    // },

    downloadResultExcel: async (
        apiServer: string,
        admDtctMstId: string,
    ): Promise<Blob | null> => {
        if (!apiServer) {
            return null;
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/adm/download/result/${admDtctMstId}`;
            const response = await axios.get(url, {
                responseType: "blob",
            });
            return response.data;
        } catch (error) {
            console.error("Failed to download result excel API:", error);
            return null;
        }
    },

    downloadTemplate: async (apiServer: string): Promise<Blob | null> => {
        console.log("downloadTemplate called with apiServer:", apiServer);
        if (!apiServer) {
            return null;
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/adm/download/template`;
            console.log("downloadTemplate url:", url);
            const response = await axios.get(url, {
                responseType: "blob",
            });
            console.log("downloadTemplate response:", response);
            return response.data;
        } catch (error) {
            console.error("Failed to download template API:", error);
            return null;
        }
    },

    getAdmList: async (
        apiServer: string,
        reqEpno: string,
    ): Promise<ApiResponseDTO<DtoAdmPnuDetectMast[]>> => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<DtoAdmPnuDetectMast[]>();
        }
        try {
            const epno = reqEpno || "guest";
            const url = `${apiServer}${apisAdm.urlBase}/adm/list?reqEpno=${epno}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error("Failed to get adm list API:", error);
            return ApiResponse.failure<DtoAdmPnuDetectMast[]>(
                ApiCode.CODE.ERROR,
                "error occurred while fetching adm list",
            );
        }
    },

    // [REMOVED] 업로드 목록 API — 엑셀 파일 직접 업로드 기능 제거
    // getAdmUploadList: async (
    //     apiServer: string,
    //     admDtctMstId: string,
    //     page: number = 1,
    //     size: number = 10,
    // ): Promise<ApiResponseDTO<{ list: DtoAdmUpload[]; count: number }>> => {
    //     if (!apiServer) {
    //         return ApiResponse.failureApiServer<{
    //             list: DtoAdmUpload[];
    //             count: number;
    //         }>();
    //     }
    //     try {
    //         const url = `${apiServer}${apisAdm.urlBase}/adm/upload/list/${admDtctMstId}?page=${page}&size=${size}`;
    //         const response = await axios.get(url);
    //         const data = await response.data;
    //         return data;
    //     } catch (error) {
    //         console.error("Failed to get adm upload list API:", error);
    //         return ApiResponse.failure<{ list: DtoAdmUpload[]; count: number }>(
    //             ApiCode.CODE.ERROR,
    //             "error occurred while fetching adm upload list",
    //         );
    //     }
    // },

    // 탐지 결과 목록 (페이지네이션) api
    getDetectionResultList: async (
        apiServer: string,
        admDtctMstId: string,
        page: number = 1,
        size: number = 10,
    ): Promise<
        ApiResponseDTO<{ list: DtoAdmPnuDetectMpng[]; count: number }>
    > => {
        if (!apiServer) {
            return ApiResponse.failureApiServer<{
                list: DtoAdmPnuDetectMpng[];
                count: number;
            }>();
        }
        try {
            const url = `${apiServer}${apisAdm.urlBase}/adm/detect/list/${admDtctMstId}?page=${page}&size=${size}`;
            const response = await axios.get(url);
            const data = await response.data;
            return data;
        } catch (error) {
            console.error("Failed to get detection result list API:", error);
            return ApiResponse.failure<{
                list: DtoAdmPnuDetectMpng[];
                count: number;
            }>(
                ApiCode.CODE.ERROR,
                "error occurred while fetching detection result list",
            );
        }
    },
};
