import type { AlertColor } from "@mui/material";
import React from "react";
import { useAppEnvContext } from "../../../../../appmain/env/app.env.provider";
import type { DtoAdmPnuDetectMpng } from "../../../dto/dto.adm.pnu.detect.mpng";
import { apisAdm } from "../../apis.adm";
import { ADM_MESSAGES, ADM_PAGINATION } from "../const";

export default function useAdmAssetManageHook({
    admDtctMstId,
    setAdmDtctMstId,
    toastStatus,
    showToast,
    onLoadData,
}: {
    admDtctMstId: string | null;
    setAdmDtctMstId: React.Dispatch<React.SetStateAction<string | null>>;
    toastStatus: {
        open: boolean;
        message: string;
        severity: AlertColor;
        loading?: boolean;
    };
    showToast: (
        message: string,
        type: "success" | "error" | "info",
        loading?: boolean,
    ) => void;
    onLoadData: () => void;
}) {
    const [resultList, setResultList] = React.useState<DtoAdmPnuDetectMpng[]>(
        [],
    );
    const [resultPage, setResultPage] = React.useState(0);
    const [resultTotalCount, setResultTotalCount] = React.useState(0);
    const [deletingId, setDeletingId] = React.useState<string | null>(null);

    const env = useAppEnvContext();

    // getDetectionResultList를 사용하여 특정 페이지의 탐지 결과 불러오기
    const loadDetectionResultPage = React.useCallback(
        async (page: number, targetId?: string) => {
            const id = targetId ?? admDtctMstId;
            if (!env.apiServer || !id) return;

            // 새 행 선택 시 admDtctMstId 업데이트
            if (targetId && targetId !== admDtctMstId) {
                setAdmDtctMstId(targetId);
            }

            try {
                const response = await apisAdm.getDetectionResultList(
                    env.apiServer,
                    id,
                    page + 1, // API는 1-indexed
                    ADM_PAGINATION.RESULT_DEFAULT_ROWS_PER_PAGE,
                );

                if (response.success && response.result) {
                    setResultList(response.result.list);
                    setResultTotalCount(response.result.count);
                    setResultPage(page);
                    if (targetId) {
                        if (response.result.list.length === 0) {
                            showToast(
                                ADM_MESSAGES.LOAD_RESULT_PAGE_EMPTY,
                                "info",
                            );
                        } else {
                            showToast(
                                ADM_MESSAGES.LOAD_RESULT_PAGE_SUCCESS,
                                "success",
                            );
                        }
                    }
                } else {
                    showToast(ADM_MESSAGES.LOAD_RESULT_PAGE_FAIL, "error");
                    console.error("결과 목록 불러오기 실패", response.message);
                }
            } catch (error) {
                console.error("loadDetectionResultPage error", error);
                showToast(ADM_MESSAGES.LOAD_RESULT_PAGE_FAIL, "error");
            }
        },
        [env.apiServer, admDtctMstId, setAdmDtctMstId, showToast],
    );

    const handleResultPageChange = React.useCallback(
        (_event: unknown, newPage: number) => {
            loadDetectionResultPage(newPage);
        },
        [loadDetectionResultPage],
    );

    const handleDeleteAdmDtctMst = React.useCallback(
        async (e: React.MouseEvent<HTMLButtonElement>, id: string) => {
            e.stopPropagation();
            if (!env.apiServer || deletingId) return;
            if (toastStatus.loading) return;

            try {
                setDeletingId(id);
                showToast(ADM_MESSAGES.DELETE_PENDING, "info", true);
                const response = await apisAdm.deleteAdmDtctMst(
                    env.apiServer,
                    id,
                );
                if (response.success) {
                    onLoadData();
                    showToast(ADM_MESSAGES.DELETE_SUCCESS, "success");
                } else {
                    showToast(ADM_MESSAGES.DELETE_FAIL, "error");
                }
            } catch (error) {
                console.error("handleDeleteAdmDtctMst error", error);
                showToast(ADM_MESSAGES.DELETE_FAIL, "error");
            } finally {
                setDeletingId(null);
            }
        },
        [env.apiServer, deletingId, toastStatus.loading, onLoadData, showToast],
    );

    return {
        resultList,
        resultPage,
        resultTotalCount,
        deletingId,
        loadDetectionResultPage,
        handleDeleteAdmDtctMst,
        handleResultPageChange,
    };
}
