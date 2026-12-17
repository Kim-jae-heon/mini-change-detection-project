import { Alert, Box, Snackbar } from "@mui/material";
import CircularProgress from "@mui/material/CircularProgress";

export default function ToastAlarm({
    toastStatus,
    handleToastClose,
}: {
    toastStatus: {
        open: boolean;
        severity: "success" | "error" | "warning" | "info";
        message: string;
        loading?: boolean;
    };
    handleToastClose: () => void;
}) {
    return (
        <Snackbar
            open={toastStatus.open}
            autoHideDuration={toastStatus.loading ? null : 3000}
            onClose={toastStatus.loading ? undefined : handleToastClose}
            anchorOrigin={{ vertical: "bottom", horizontal: "center" }}
            sx={{ zIndex: (theme) => theme.zIndex.modal + 2000 }}
        >
            <Alert
                onClose={toastStatus.loading ? undefined : handleToastClose}
                severity={toastStatus.severity}
                icon={toastStatus.loading ? false : undefined}
                sx={{ width: "100%", borderRadius: 2, fontWeight: 600 }}
            >
                <Box sx={{ display: "flex", alignItems: "center", gap: 1 }}>
                    {toastStatus.loading && (
                        <CircularProgress
                            size={16}
                            color="inherit"
                            thickness={5}
                        />
                    )}
                    {toastStatus.message}
                </Box>
            </Alert>
        </Snackbar>
    );
}
