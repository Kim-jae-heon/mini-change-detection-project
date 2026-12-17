import type { AlertColor } from "@mui/material";
import { useAppEnvContext } from "../../../../../appmain/env/app.env.provider";
import { apisAdm } from "../../apis.adm";
import { ADM_FILE_NAMES, ADM_MESSAGES } from "../const";

export function useAdmAssetChnDtctTemplateDownloadHook({
    showToast,
}: {
    showToast: (message: string, severity: AlertColor, loading: boolean) => void;
}) {
    const env = useAppEnvContext();

    const handleDownloadTemplate = async () => {
        if (!env.apiServer) return;
        const blob = await apisAdm.downloadTemplate(env.apiServer);
        if (blob === null) {
            showToast(ADM_MESSAGES.DOWNLOAD_TEMPLATE_FAIL, 'error', false);
            return;
        }

        if (blob.type === 'application/json') {
            const text = await blob.text();
            console.error('Server error:', text);
            showToast(ADM_MESSAGES.SERVER_ERROR, 'error', false);
            return;
        }

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = ADM_FILE_NAMES.DOWNLOAD_TEMPLATE;

        document.body.appendChild(link);
        link.click();
        link.remove();

        window.URL.revokeObjectURL(url);
    };

    return {
        handleDownloadTemplate
    }
}