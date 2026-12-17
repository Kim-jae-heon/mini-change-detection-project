import type { AlertColor } from "@mui/material";
import React from "react";
import { useAppEnvContext } from "../../../../../appmain/env/app.env.provider";
import { apisAdm } from "../../apis.adm";
import { ADM_FILE_NAMES, ADM_MESSAGES } from "../const";

export default function useAdmAssetChnDtctResultDownloadHook({
    admDtctMstId,
    showToast,
}: {
    admDtctMstId: string | null;
    showToast: (
        message: string,
        severity: AlertColor,
        loading?: boolean,
    ) => void;
}) {
    const env = useAppEnvContext();
    const [downloadingId, setDownloadingId] = React.useState<string | null>(
        null,
    );

    const handleDownloadResult = React.useCallback(
        async (id?: string) => {
            if (!env.apiServer) return;
            const targetId = id || admDtctMstId;
            if (!targetId) return;
            if (downloadingId === targetId) return;

            setDownloadingId(targetId);
            showToast(ADM_MESSAGES.DOWNLOAD_RESULT_PENDING, "info", true);

            try {
                const blob = await apisAdm.downloadResultExcel(
                    env.apiServer,
                    targetId,
                );
                if (blob === null) {
                    showToast(ADM_MESSAGES.DOWNLOAD_RESULT_FAIL, "error");
                    return;
                }

                if (blob.type === "application/json") {
                    const text = await blob.text();
                    console.error("Server error:", text);
                    showToast(ADM_MESSAGES.SERVER_ERROR, "error");
                    return;
                }

                const url = window.URL.createObjectURL(blob);
                const link = document.createElement("a");
                link.href = url;
                link.setAttribute("download", ADM_FILE_NAMES.DOWNLOAD_RESULT);
                document.body.appendChild(link);
                link.click();
                link.remove();
                window.URL.revokeObjectURL(url);

                showToast(ADM_MESSAGES.DOWNLOAD_RESULT_SUCCESS, "success");
            } finally {
                setDownloadingId(null);
            }
        },
        [env.apiServer, admDtctMstId, downloadingId, showToast],
    );

    return {
        downloadingId,
        handleDownloadResult,
    };
}
