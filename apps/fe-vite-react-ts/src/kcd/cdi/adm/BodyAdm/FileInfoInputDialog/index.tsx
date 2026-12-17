import PlayArrowTwoToneIcon from "@mui/icons-material/PlayArrowTwoTone";
import StorageIcon from "@mui/icons-material/Storage";
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    FormControl,
    InputLabel,
    MenuItem,
    Select,
    Typography,
    type AlertColor,
} from "@mui/material";
import React from "react";
import { useAppEnvContext } from "../../../../../appmain/env/app.env.provider";
import type { DtoChnDetectMast } from "../../../dto/dto.chn.detect.mast";
import { apisAdm } from "../../apis.adm";
import { ADM_COLORS, ADM_MESSAGES, ADM_UI_TEXT } from "../const";

interface FileInfoInputDialogProps {
    chnDialogOpen: boolean;
    setChnDialogOpen: (open: boolean) => void;
    setAdmDtctMstId: (id: string | null) => void;
    setIsUploadLoading: (loading: boolean) => void;
    onLoadData: (targetId?: string) => Promise<void>;
    showSuccessToast: (message: string, severity: AlertColor) => void;
    reqEpno: string;
}

export const FileInfoInputDialog = ({
    chnDialogOpen,
    setChnDialogOpen,
    onLoadData,
    setAdmDtctMstId,
    setIsUploadLoading,
    showSuccessToast,
    reqEpno,
}: FileInfoInputDialogProps) => {
    const [newItem, setNewItem] = React.useState<DtoChnDetectMast>({
        reqEpno: "123456",
        reqIp: "127.0.0.1",
    });

    const [currentExistingYearsPair, setCurrentExistingYearsPair] =
        React.useState<(string | undefined)[]>([]);

    const env = useAppEnvContext();

    const handleRegistFromOracle = React.useCallback(async () => {
        if (!newItem.pairYrs) return;
        const selectedYearsInString = newItem.pairYrs.split(":")[1].trim();
        const selectedYears = selectedYearsInString.split("-");
        const cprsYr = selectedYears[0].trim();
        const crtrYr = selectedYears[1].trim();

        setIsUploadLoading(true);
        try {
            const response = await apisAdm.registPnuFromOracle(env.apiServer!, {
                cprsYr,
                crtrYr,
                crtEpno: reqEpno,
                crtIp: newItem.reqIp,
            });
            if (response.success && response.result) {
                const currentAdmId = String(response.result.admDtctMstId);
                setAdmDtctMstId(currentAdmId);
                await onLoadData(currentAdmId);
                showSuccessToast(ADM_MESSAGES.REGIST_SUCCESS, "success");
                setChnDialogOpen(false);
            } else {
                showSuccessToast(
                    response.message || ADM_MESSAGES.REGIST_FAIL,
                    "error",
                );
            }
        } catch (error: any) {
            showSuccessToast(
                error.message || ADM_MESSAGES.REGIST_FAIL,
                "error",
            );
        } finally {
            setIsUploadLoading(false);
        }
    }, [
        newItem,
        env.apiServer,
        reqEpno,
        setIsUploadLoading,
        setAdmDtctMstId,
        onLoadData,
        setChnDialogOpen,
        showSuccessToast,
    ]);

    React.useEffect(() => {
        const getCurrentYears = async () => {
            const response = await apisAdm.getCurrentExistYears(env.apiServer!);

            const result: DtoChnDetectMast[] = response.result;
            if (response.success && response.result) {
                const yearsPair = result.map(
                    (item) =>
                        `비교년도-기준년도 : ${item.cprsYr}-${item.crtrYr}`,
                );
                const uniqueYearsPair = [...new Set(yearsPair)];
                setCurrentExistingYearsPair(uniqueYearsPair);
            }
        };

        getCurrentYears();
    }, [env.apiServer]);

    return (
        <Dialog
            open={chnDialogOpen}
            onClose={() => setChnDialogOpen(false)}
            maxWidth="sm"
            fullWidth
            sx={{
                borderRadius: 0,
                boxShadow: "none",
                border: `1px solid #DADADA`,
            }}
        >
            <DialogTitle
                sx={{
                    fontWeight: 800,
                    color: ADM_COLORS.TEXT_MAIN,
                    borderBottom: `1px solid ${ADM_COLORS.BORDER}`,
                    px: 3,
                    py: 2,
                    display: "flex",
                    alignItems: "center",
                    gap: 1.5,
                }}
            >
                <PlayArrowTwoToneIcon color="primary" />
                <Typography
                    variant="h6"
                    sx={{ fontWeight: 800, color: ADM_COLORS.TEXT_MAIN }}
                >
                    {ADM_UI_TEXT.DIALOG_TITLE}
                </Typography>
            </DialogTitle>
            <DialogContent sx={{ px: 3, py: 1.5, overflow: "visible" }}>
                <FormControl fullWidth size="small" sx={{ mt: 2 }}>
                    <InputLabel id="pairYrs-label" required>
                        {ADM_UI_TEXT.YEAR_GROUP}
                    </InputLabel>
                    <Select
                        labelId="pairYrs-label"
                        label="비교년도"
                        value={newItem.pairYrs || ""}
                        onChange={(e) =>
                            setNewItem({
                                ...newItem,
                                pairYrs: e.target.value as string,
                            })
                        }
                    >
                        {currentExistingYearsPair.map((pairYears) => (
                            <MenuItem
                                key={pairYears}
                                value={pairYears}
                                disabled={!pairYears}
                            >
                                {pairYears}
                            </MenuItem>
                        ))}
                    </Select>
                </FormControl>
            </DialogContent>
            <DialogActions
                sx={{
                    px: 3,
                    py: 2,
                    borderTop: `1px solid ${ADM_COLORS.BORDER}`,
                    gap: 1,
                }}
            >
                <Button
                    onClick={() => {
                        setChnDialogOpen(false);
                    }}
                    sx={{
                        color: ADM_COLORS.TEXT_SUB,
                        fontWeight: 600,
                        textTransform: "none",
                    }}
                >
                    {ADM_UI_TEXT.CANCEL}
                </Button>
                <Button
                    variant="contained"
                    onClick={handleRegistFromOracle}
                    disabled={!newItem.pairYrs}
                    sx={{
                        borderRadius: 0,
                        px: 3,
                        fontWeight: 700,
                        textTransform: "none",
                        color: ADM_COLORS.TEXT_EVENT_BUTTON,
                        bgcolor: ADM_COLORS.BG_GRADIENT_ORANGE,
                    }}
                    startIcon={<StorageIcon />}
                >
                    {ADM_UI_TEXT.SUBMIT_ORACLE_REGISTRATION}
                </Button>
            </DialogActions>
        </Dialog>
    );
};
