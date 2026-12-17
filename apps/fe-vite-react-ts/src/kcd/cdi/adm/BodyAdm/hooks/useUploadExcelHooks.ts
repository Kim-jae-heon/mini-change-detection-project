import React from "react";
import { useAppEnvContext } from "../../../../../appmain/env/app.env.provider";
import type { AlertColor } from "@mui/material";
import { ADM_MESSAGES } from "../const";

export function useUploadExcelHooks({
    isUploadLoading,
    setPendingFile,
    setAdmDtctMstId,
    setChnDialogOpen,
    showToast,
}: {
    isUploadLoading: boolean;
    setPendingFile: React.Dispatch<React.SetStateAction<File | null>>;
    setAdmDtctMstId: React.Dispatch<React.SetStateAction<string | null>>;
    setChnDialogOpen: React.Dispatch<React.SetStateAction<boolean>>;
    showToast: (message: string, severity: AlertColor, loading?: boolean) => void;
}) {
    const env = useAppEnvContext();

    const handleFileChange = React.useCallback(async (event: React.ChangeEvent<HTMLInputElement>) => {
        if (!env.apiServer || isUploadLoading) {
            if (!env.apiServer) {
                showToast(ADM_MESSAGES.CONFIG_NOT_READY, 'error');
            }
            if (event.target) {
                event.target.value = '';
            }
            return;
        }

        if (event.target.files && event.target.files.length > 0) {
            const file = event.target.files[0];
            setPendingFile(file);
            setAdmDtctMstId(null); // Clear selected item when a new file is picked
            setChnDialogOpen(true);

            if (event.target) {
                event.target.value = '';
            }
        }
    }, [env.apiServer, isUploadLoading, showToast, setPendingFile, setAdmDtctMstId, setChnDialogOpen]);

    return {
        handleFileChange
    }
}
