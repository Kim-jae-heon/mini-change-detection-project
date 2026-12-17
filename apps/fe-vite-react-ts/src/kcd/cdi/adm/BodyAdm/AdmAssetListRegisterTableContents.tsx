import React from "react";
import { useAppEnvContext } from "../../../../appmain/env/app.env.provider";
import type { DtoAdmPnuDetectMast } from "../../dto/dto.adm.pnu.detect.mast";

import DeleteTwoToneIcon from "@mui/icons-material/DeleteTwoTone";
import Box from '@mui/material/Box';
import CircularProgress from "@mui/material/CircularProgress";
import IconButton from '@mui/material/IconButton';
import LinearProgress from "@mui/material/LinearProgress";
import TableCell from "@mui/material/TableCell";
import TableRow from "@mui/material/TableRow";
import Typography from "@mui/material/Typography";

import { apisAdm } from '../apis.adm';
import { ADM_COLORS, ADM_CONFIG, EXCN_STEP } from "./const";

/**
 * 개별 행 컴포넌트: 스스로 자신의 진행도를 체크함
 */
export const AdmAssetRow: React.FC<{
    item: DtoAdmPnuDetectMast;
    index: number;
    isSelected: boolean;
    onSelect: () => void;
    onDownload: () => void;
    onDelete: (e: React.MouseEvent<HTMLButtonElement>) => void;
    isDeleting: boolean;
    isDownloading: boolean;
    handleDownloadIconChanger: (status: string) => React.ReactNode;
    onUpdate: (updatedItem: DtoAdmPnuDetectMast) => void;
}> = ({ item, index, isSelected, onSelect, onDownload, onDelete, isDeleting, isDownloading, handleDownloadIconChanger, onUpdate }) => {
    const env = useAppEnvContext();

    React.useEffect(() => {
        // 진행 중인 경우에만 폴링 시작
        if (
            item.excnStep === EXCN_STEP.DONE ||
            item.excnStep === EXCN_STEP.NONE ||
            !item.admDtctMstId ||
            !env.apiServer
        ) {
            return;
        }

        const poll = async () => {
            try {
                const response = await apisAdm.progressAdmDtctMst(
                    env.apiServer!,
                    item.admDtctMstId,
                );
                if (
                    response.success &&
                    response.result &&
                    response.result.length > 0
                ) {
                    const latestExcn = response.result[0];
                    // 부모의 데이터와 다를 경우에만 업데이트 호출
                    if (
                        latestExcn.excnStep !== item.excnStep ||
                        latestExcn.excnPgrt !== item.excnPgrt
                    ) {
                        onUpdate({
                            ...item,
                            excnStep: latestExcn.excnStep ?? item.excnStep,
                            excnPgrt: latestExcn.excnPgrt ?? item.excnPgrt,
                        });
                    }
                }
            } catch (err) {
                console.error("Row progress poll error", err);
            }
        };

        const intervalId = setInterval(poll, ADM_CONFIG.POLLING_INTERVAL);
        return () => clearInterval(intervalId);
    }, [env.apiServer, onUpdate, item]);

    return (
        <TableRow
            hover
            selected={isSelected}
            onClick={onSelect}
            sx={{
                cursor: "pointer",
                "&:last-child td, &:last-child th": { border: 0 },
            }}
        >
            <TableCell
                align="center"
                sx={{
                    color: ADM_COLORS.TEXT_SUB,
                    fontSize: "0.75rem",
                    whiteSpace: "nowrap",
                }}
            >
                {index + 1}
            </TableCell>
            <TableCell
                align="center"
                sx={{
                    fontWeight: 500,
                    whiteSpace: "nowrap",
                    maxWidth: 150,
                    overflow: "hidden",
                    textOverflow: "ellipsis",
                }}
            >
                {item.crtrYr +
                    "-" +
                    item.cprsYr +
                    " 비교 데이터 " +
                    "(" +
                    item.crtDt +
                    ")"}
            </TableCell>
            <TableCell align="center">
                <Box
                    sx={{
                        display: "flex",
                        alignItems: "center",
                        gap: 1,
                        minWidth: 100,
                    }}
                >
                    <LinearProgress
                        variant="determinate"
                        value={Number(item.excnPgrt || 0)}
                        sx={{
                            flexGrow: 1,
                            height: 6,
                            borderRadius: 0,
                            bgcolor: ADM_COLORS.GRAY_LIGHT,
                            "& .MuiLinearProgress-bar": {
                                bgcolor:
                                    item.excnStep === EXCN_STEP.DONE
                                        ? ADM_COLORS.SUCCESS
                                        : ADM_COLORS.PRIMARY,
                            },
                        }}
                    />
                    <Typography
                        variant="caption"
                        sx={{
                            fontWeight: 700,
                            color:
                                item.excnStep === EXCN_STEP.DONE
                                    ? ADM_COLORS.SUCCESS
                                    : ADM_COLORS.PRIMARY,
                            width: "40px",
                            textAlign: "right",
                            flexShrink: 0,
                        }}
                    >
                        {item.excnPgrt || 0}%
                    </Typography>
                </Box>
            </TableCell>
            <TableCell align="center">
                {isDownloading ? (
                    <CircularProgress
                        size={20}
                        sx={{ color: ADM_COLORS.WARNING }}
                    />
                ) : (
                    <IconButton
                        size="small"
                        onClick={(e) => {
                            e.stopPropagation();
                            onDownload();
                        }}
                        disabled={isDownloading}
                        sx={{
                            color: ADM_COLORS.WARNING,
                            "&:hover": { bgcolor: "rgba(71, 89, 84, 0.1)" },
                        }}
                    >
                        {handleDownloadIconChanger(item.excnStep || EXCN_STEP.NONE)}
                    </IconButton>
                )}
            </TableCell>
            <TableCell align="center">
                {isDeleting ? (
                    <CircularProgress
                        size={20}
                        sx={{ color: ADM_COLORS.ERROR }}
                    />
                ) : (
                    <IconButton
                        size="small"
                        onClick={onDelete}
                        sx={{
                            color: ADM_COLORS.ERROR,
                            "&:hover": { bgcolor: "rgba(52, 52, 52, 0.1)" },
                        }}
                    >
                        <DeleteTwoToneIcon fontSize="small" />
                    </IconButton>
                )}
            </TableCell>
        </TableRow>
    );
};