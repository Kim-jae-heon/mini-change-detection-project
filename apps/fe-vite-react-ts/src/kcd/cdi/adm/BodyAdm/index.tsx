
import DownloadTwoToneIcon from "@mui/icons-material/DownloadTwoTone";
import FileDownloadOffTwoToneIcon from "@mui/icons-material/FileDownloadOffTwoTone";
import HourglassEmptyTwoToneIcon from "@mui/icons-material/HourglassEmptyTwoTone";
import StorageIcon from "@mui/icons-material/Storage";
import {
    Box,
    IconButton,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TablePagination,
    TableRow,
    Typography,
    type AlertColor,
} from "@mui/material";
import React from "react";

import { useAppEnvContext } from '../../../../appmain/env/app.env.provider';
import type { DtoAdmPnuDetectMast } from '../../dto/dto.adm.pnu.detect.mast';

import ToastAlarm from "../ToastAlarm";
import AdmAssetChnDtctTableContents from './AdmAssetChnDtctTableContents';
import { AdmAssetRow } from "./AdmAssetListRegisterTableContents";
import {
    ADM_ASSET_LIST_HEADERS,
    ADM_COLORS,
    ADM_DETECTION_RESULT_HEADERS,
    // ADM_FILE_CONFIG, // [REMOVED] 엑셀 파일 직접 업로드 기능 제거
    ADM_PAGINATION,
    ADM_UI_TEXT,
    EXCN_STEP,
} from "./const";
import { FileInfoInputDialog } from "./FileInfoInputDialog";
import useAdmAssetChnDtctResultDownloadHook from "./hooks/useAdmAssetChnDtctResultDownloadHook";
import useAdmAssetManageHook from "./hooks/useAdmAssetManageHook";
import useLoadDataHook from "./hooks/useLoadDataHook";
import { useAdmAssetChnDtctTemplateDownloadHook } from "./hooks/useTemplateExcelDownloadHook";
// [REMOVED] 엑셀 파일 직접 업로드 기능 제거 — Oracle 직접 동기화로 대체
// import { useUploadExcelHooks } from "./hooks/useUploadExcelHooks";

export const BodyAdm: React.FC<{reqEpno: string}> = ({reqEpno}) => {

    const env = useAppEnvContext();

    const [isUploadLoading, setIsUploadLoading] = React.useState<boolean>(false);
    const [admDtctMstId, setAdmDtctMstId] = React.useState<string | null>(null);

    const [chnDialogOpen, setChnDialogOpen] = React.useState<boolean>(false);

    // Pagination state
    const [page, setPage] = React.useState(0);
    const [dataAdmList, setDataAdmList] = React.useState<DtoAdmPnuDetectMast[]>([]);

    // Toast state
    const [toastStatus, setToastStatus] = React.useState<{
        open: boolean;
        message: string;
        severity: AlertColor;
        loading?: boolean;
    }>({
        open: false,
        message: '',
        severity: 'success'
    });
    // get요청으로 목록 갱신 및 받아오는 데이터를 가공해서 count를 페이징에 사용
    const { totalCount, onLoadData } = useLoadDataHook({ setDataAdmList, reqEpno });

    const handleToastClose = () => setToastStatus(prev => ({ ...prev, open: false }));
    const showToast = React.useCallback((message: string, severity: AlertColor = 'success', loading: boolean = false) => {
        setToastStatus({ open: true, message, severity, loading });
    }, [setToastStatus]);

    // 행정재산 목록 관리
    const {
        resultList,
        resultPage,
        resultTotalCount,
        deletingId,
        loadDetectionResultPage,
        handleDeleteAdmDtctMst,
        handleResultPageChange,
    } = useAdmAssetManageHook({
        admDtctMstId,
        setAdmDtctMstId,
        toastStatus,
        showToast,
        onLoadData,
    });
    // 엑셀 양식 다운로드
    const { handleDownloadTemplate } = useAdmAssetChnDtctTemplateDownloadHook({
        showToast,
    });
    // 결과 엑셀 다운로드
    const { downloadingId, handleDownloadResult } =
        useAdmAssetChnDtctResultDownloadHook({
            admDtctMstId,
            showToast,
        });


    // [REMOVED] 엑셀 파일 직접 업로드 기능 제거
    // const fileInputRef = React.useRef<HTMLInputElement>(null);

    const handleChangePage = React.useCallback((_event: unknown, newPage: number) => {
        setPage(newPage);
    }, [setPage]);

    const handleDownloadIconChanger = React.useCallback((status: string) => {
        switch (status) {
            case EXCN_STEP.NONE:
                return <FileDownloadOffTwoToneIcon fontSize="small" color="disabled" />;
            case EXCN_STEP.DONE:
                return <DownloadTwoToneIcon fontSize="small" />
            default:
                return (
                    <HourglassEmptyTwoToneIcon
                        fontSize="small"
                        color="action"
                        sx={{
                            animation: 'spin 2s linear infinite',
                            '@keyframes spin': {
                                '0%': {
                                    transform: 'rotate(0deg)',
                                },
                                '100%': {
                                    transform: 'rotate(360deg)',
                                },
                            },
                        }}
                    />
                );
        }
    }, []);

    return (
        <Box
            sx={{
                width: "100%",
                height: `calc(100vh - 48px)`,
                background: ADM_COLORS.BG_GRADIENT,
                p: 2,
                display: "flex",
                flexDirection: "column",
                gap: 2,
                boxSizing: "border-box",
                overflow: "hidden",
            }}
        >
            {/* 헤더 섹션 */}
            <Box
                sx={{
                    mb: 0,
                    textAlign: "left",
                    borderLeft: `4px solid ${ADM_COLORS.PRIMARY}`,
                    pl: 1.5,
                    flexShrink: 0,
                }}
            >
                <Typography
                    variant="h5"
                    sx={{
                        fontWeight: 800,
                        color: ADM_COLORS.TEXT_MAIN,
                        letterSpacing: "-0.5px",
                    }}
                >
                    {ADM_UI_TEXT.TITLE}
                </Typography>
                <Typography
                    variant="caption"
                    sx={{ color: ADM_COLORS.TEXT_SUB, mt: 0, display: "block" }}
                >
                    {ADM_UI_TEXT.SUBTITLE}
                </Typography>
            </Box>

            <Box
                sx={{
                    display: "grid",
                    gridTemplateColumns: "1fr",
                    gap: 2,
                    flexShrink: 0,
                    height: "45%",
                }}
            >
                {/* 섹션 1: 행정재산 목록 등록 및 관리 */}
                <Paper
                    elevation={0}
                    sx={{
                        p: 2,
                        borderRadius: 0,
                        bgcolor: "white",
                        border: `1px solid ${ADM_COLORS.BORDER}`,
                        display: "flex",
                        flexDirection: "column",
                        overflowX: "hidden",
                    }}
                >
                    <Box
                        sx={{
                            display: "flex",
                            justifyContent: "space-between",
                            alignItems: "center",
                            mb: 2,
                            height: "48px",
                        }}
                    >
                        <Typography
                            variant="h6"
                            sx={{
                                fontWeight: 700,
                                display: "flex",
                                alignItems: "center",
                                gap: 1,
                                fontSize: "1.1rem",
                            }}
                        >
                            {ADM_UI_TEXT.LIST_TITLE}
                        </Typography>

                        <Box sx={{ display: "flex", gap: 1 }}>
                            {/* [REMOVED] 엑셀 파일 직접 업로드 기능 제거 — Oracle 직접 동기화로 대체
                            <input
                                accept={ADM_FILE_CONFIG.ACCEPT_EXTENSIONS}
                                style={{ display: "none" }}
                                id={ADM_FILE_CONFIG.UPLOAD_INPUT_ID}
                                type="file"
                                ref={fileInputRef}
                                onChange={handleFileChange}
                            />
                            */}
                            <IconButton
                                onClick={() => {
                                    if (isUploadLoading || !env.apiServer) {
                                        return;
                                    }
                                    setChnDialogOpen(true);
                                }}
                                disabled={isUploadLoading || !env.apiServer}
                                sx={{
                                    borderRadius: 0,
                                    px: 2.5,
                                    py: 1,
                                    bgcolor: ADM_COLORS.BG_GRADIENT_ORANGE,
                                    color: ADM_COLORS.TEXT_EVENT_BUTTON,
                                    "&:hover": {
                                        bgcolor: ADM_COLORS.PRIMARY_HOVER,
                                    },
                                }}
                            >
                                <StorageIcon sx={{ mr: 1 }} />
                                <Typography
                                    variant="subtitle2"
                                    sx={{ fontWeight: 600 }}
                                >
                                    {ADM_UI_TEXT.ORACLE_DATA_LOAD}
                                </Typography>
                            </IconButton>
                            <IconButton
                                onClick={handleDownloadTemplate}
                                disabled={isUploadLoading || !env.apiServer}
                                sx={{
                                    borderRadius: 0,
                                    px: 2.5,
                                    py: 1,
                                    bgcolor: "white",
                                    color: ADM_COLORS.PRIMARY,
                                    border: `1px solid ${ADM_COLORS.GRAY_BORDER}`,
                                    "&:hover": {
                                        bgcolor: ADM_COLORS.BG_LIGHT,
                                        borderColor: ADM_COLORS.PRIMARY,
                                    },
                                }}
                            >
                                <DownloadTwoToneIcon sx={{ mr: 1 }} />
                                <Typography
                                    variant="subtitle2"
                                    sx={{ fontWeight: 600 }}
                                >
                                    {ADM_UI_TEXT.DOWNLOAD_TEMPLATE}
                                </Typography>
                            </IconButton>
                        </Box>
                    </Box>

                    <TableContainer
                        sx={{
                            flexGrow: 1,
                            borderRadius: 0,
                            border: `1px solid ${ADM_COLORS.GRAY_BORDER}`,
                            overflow: "auto",
                        }}
                    >
                        <Table stickyHeader size="small">
                            <TableHead>
                                <TableRow>
                                    {ADM_ASSET_LIST_HEADERS.map((header) => (
                                        <TableCell
                                            key={header.label}
                                            align={header.align}
                                            sx={{
                                                bgcolor: ADM_COLORS.BG_LIGHT,
                                                fontWeight: 700,
                                                whiteSpace: "nowrap",
                                            }}
                                        >
                                            {header.label}
                                        </TableCell>
                                    ))}
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {dataAdmList.length > 0 ? (
                                    dataAdmList
                                        .slice(
                                            page *
                                                ADM_PAGINATION.DEFAULT_ROWS_PER_PAGE,
                                            page *
                                                ADM_PAGINATION.DEFAULT_ROWS_PER_PAGE +
                                                ADM_PAGINATION.DEFAULT_ROWS_PER_PAGE,
                                        )
                                        .map((item, index) => (
                                            <AdmAssetRow
                                                key={item.admDtctMstId}
                                                item={item}
                                                index={
                                                    page *
                                                        ADM_PAGINATION.DEFAULT_ROWS_PER_PAGE +
                                                    index
                                                }
                                                isSelected={
                                                    admDtctMstId ===
                                                    item.admDtctMstId
                                                }
                                                onSelect={() => {
                                                    if (
                                                        admDtctMstId ===
                                                        item.admDtctMstId
                                                    )
                                                        return;
                                                    loadDetectionResultPage(
                                                        0,
                                                        item.admDtctMstId,
                                                    );
                                                }}
                                                onDownload={() =>
                                                    handleDownloadResult(
                                                        item.admDtctMstId,
                                                    )
                                                }
                                                onDelete={(e) => {
                                                    if (item.admDtctMstId) {
                                                        handleDeleteAdmDtctMst(
                                                            e,
                                                            item.admDtctMstId,
                                                        );
                                                    }
                                                }}
                                                isDeleting={
                                                    deletingId ===
                                                    item.admDtctMstId
                                                }
                                                isDownloading={
                                                    downloadingId ===
                                                    item.admDtctMstId
                                                }
                                                handleDownloadIconChanger={
                                                    handleDownloadIconChanger
                                                }
                                                onUpdate={(updatedItem) => {
                                                    setDataAdmList((prev) =>
                                                        prev.map((p) =>
                                                            p.admDtctMstId ===
                                                            updatedItem.admDtctMstId
                                                                ? updatedItem
                                                                : p,
                                                        ),
                                                    );
                                                }}
                                            />
                                        ))
                                ) : (
                                    <TableRow>
                                        <TableCell
                                            colSpan={
                                                ADM_ASSET_LIST_HEADERS.length
                                            }
                                            align="center"
                                            sx={{
                                                py: 10,
                                                color: ADM_COLORS.TEXT_GRAY,
                                            }}
                                        >
                                            {ADM_UI_TEXT.NO_DATA}
                                        </TableCell>
                                    </TableRow>
                                )}
                            </TableBody>
                        </Table>
                    </TableContainer>
                    <TablePagination
                        component="div"
                        count={totalCount}
                        page={page}
                        onPageChange={handleChangePage}
                        rowsPerPage={ADM_PAGINATION.DEFAULT_ROWS_PER_PAGE}
                        rowsPerPageOptions={
                            ADM_PAGINATION.ROWS_PER_PAGE_OPTIONS
                        }
                        sx={{
                            borderTop: `1px solid ${ADM_COLORS.GRAY_BORDER}`,
                            overflowY: "hidden",
                        }}
                    />
                </Paper>
            </Box>

            {/* 섹션 2: 탐지 결과 테이블 */}
            <Paper
                elevation={0}
                sx={{
                    p: 2,
                    borderRadius: 0,
                    bgcolor: "white",
                    border: `1px solid ${ADM_COLORS.BORDER}`,
                    flexGrow: 1,
                    display: "flex",
                    flexDirection: "column",
                    overflow: "hidden",
                }}
            >
                <Box
                    sx={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        mb: 2,
                        flexShrink: 0,
                    }}
                >
                    <Box
                        sx={{
                            display: "flex",
                            alignItems: "baseline",
                            gap: 1.5,
                        }}
                    >
                        <Typography
                            variant="h6"
                            sx={{
                                fontWeight: 700,
                                color: ADM_COLORS.TEXT_MAIN,
                                fontSize: "1.1rem",
                            }}
                        >
                            {ADM_UI_TEXT.RESULT_TITLE}
                        </Typography>
                        <Typography
                            variant="caption"
                            sx={{ color: ADM_COLORS.TEXT_SUB, fontWeight: 500 }}
                        >
                            {`${ADM_UI_TEXT.SELECTED_ID}: ${admDtctMstId || ADM_UI_TEXT.NONE}`}
                        </Typography>
                    </Box>

                    <IconButton
                        onClick={() => {
                            if (!admDtctMstId) return;
                            handleDownloadResult(admDtctMstId);
                        }}
                        disabled={
                            !admDtctMstId ||
                            downloadingId === admDtctMstId ||
                            resultList.length === 0
                        }
                        sx={{
                            borderRadius: 0,
                            px: 2.5,
                            py: 1,
                            bgcolor: ADM_COLORS.BG_GRADIENT_ORANGE,
                            color: ADM_COLORS.TEXT_EVENT_BUTTON,
                            "&:hover": {
                                bgcolor: ADM_COLORS.PRIMARY_HOVER,
                            },
                        }}
                    >
                        {admDtctMstId && downloadingId === admDtctMstId ? (
                            <HourglassEmptyTwoToneIcon
                                sx={{
                                    mr: 1,
                                    animation: "spin 2s linear infinite",
                                    "@keyframes spin": {
                                        "0%": { transform: "rotate(0deg)" },
                                        "100%": { transform: "rotate(360deg)" },
                                    },
                                }}
                            />
                        ) : (
                            <DownloadTwoToneIcon sx={{ mr: 1 }} />
                        )}
                        <Typography
                            variant="subtitle2"
                            sx={{ fontWeight: 600 }}
                        >
                            {ADM_UI_TEXT.DOWNLOAD_RESULT}
                        </Typography>
                    </IconButton>
                </Box>

                <TableContainer
                    sx={{
                        flexGrow: 1,
                        borderRadius: 0,
                        border: `1px solid ${ADM_COLORS.GRAY_BORDER}`,
                        overflow: "auto",
                        display: resultList.length === 0 ? "none" : undefined,
                    }}
                >
                    <Table stickyHeader size="small">
                        <TableHead>
                            <TableRow>
                                {ADM_DETECTION_RESULT_HEADERS.map((header) => (
                                    <TableCell
                                        key={header.label}
                                        align={header.align}
                                        sx={{
                                            bgcolor: ADM_COLORS.BG_LIGHT,
                                            color: ADM_COLORS.TEXT_MAIN,
                                            fontWeight: 600,
                                            whiteSpace: "nowrap",
                                        }}
                                    >
                                        {header.label}
                                    </TableCell>
                                ))}
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {resultList.map((row, idx) => (
                                <AdmAssetChnDtctTableContents
                                    key={row.pnuDtctId ?? idx}
                                    row={row}
                                />
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
                {resultList.length === 0 && (
                    <Box
                        sx={{
                            flexGrow: 1,
                            display: "flex",
                            justifyContent: "center",
                            alignItems: "center",
                            border: `1px solid ${ADM_COLORS.GRAY_BORDER}`,
                        }}
                    >
                        <Typography sx={{ color: ADM_COLORS.TEXT_SUB }}>
                            {ADM_UI_TEXT.NO_ANALYSIS_DATA}
                        </Typography>
                    </Box>
                )}
                {resultList.length > 0 && (
                    <TablePagination
                        component="div"
                        count={resultTotalCount}
                        page={resultPage}
                        onPageChange={handleResultPageChange}
                        rowsPerPage={
                            ADM_PAGINATION.RESULT_DEFAULT_ROWS_PER_PAGE
                        }
                        rowsPerPageOptions={
                            ADM_PAGINATION.RESULT_ROWS_PER_PAGE_OPTIONS
                        }
                        sx={{
                            borderTop: `1px solid ${ADM_COLORS.GRAY_BORDER}`,
                            flexShrink: 0,
                            overflowY: "hidden",
                        }}
                    />
                )}
            </Paper>

            {chnDialogOpen && (
                <FileInfoInputDialog
                    chnDialogOpen={chnDialogOpen}
                    setChnDialogOpen={setChnDialogOpen}
                    onLoadData={onLoadData}
                    setAdmDtctMstId={setAdmDtctMstId}
                    setIsUploadLoading={setIsUploadLoading}
                    showSuccessToast={showToast}
                    reqEpno={reqEpno}
                />
            )}

            <ToastAlarm
                toastStatus={toastStatus}
                handleToastClose={handleToastClose}
            />
        </Box>
    );
};