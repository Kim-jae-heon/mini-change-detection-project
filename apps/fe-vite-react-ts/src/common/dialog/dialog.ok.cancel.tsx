import { createElement, useState } from 'react';

export interface DialogOkCancelProps {
    title?: string;
    message: string;
    okEnabled?: boolean;
    okLabel?: string;
    cancelEnabled?: boolean;
    cancelLabel?: string;
    closeWhenBackdropClick?: boolean;
    closeWhenEscape?: boolean;
}

export const dialogOkCancel = (props: DialogOkCancelProps) => (
    new Promise<boolean>(async (resolve) => {
        const {
            title = 'Dialog',
            message,
            okEnabled = true,
            okLabel = 'OK',
            cancelEnabled = true,
            cancelLabel = 'Cancel',
        } = props;

        const { createRoot } = await import('react-dom/client');
        const container = document.createElement('div');
        document.body.appendChild(container);
        const root = createRoot(container);
        const M = await import('@mui/material');
        const InnerDialog: React.FC = () => {
            const [open, setOpen] = useState(true);
            const handleClose = (result: boolean) => {
                setOpen(false);
                resolve(result);
                setTimeout(() => {
                    try {
                        root.unmount();
                    } catch {
                    }
                    if (container.parentNode) container.parentNode.removeChild(container);
                }, 0);
            };
            return (
                <M.Dialog open={open}
                    onClose={(event, reason) => {
                        if (event) { /* for no-warning */ }
                        if (props.closeWhenBackdropClick === false && reason === 'backdropClick') return;
                        if (props.closeWhenEscape === false && reason === 'escapeKeyDown') return;
                        handleClose(false);
                    }}
                    disableRestoreFocus
                    disableEnforceFocus
                    keepMounted={false}
                >
                    <M.DialogTitle>{title}</M.DialogTitle>
                    <M.DialogContent>
                        <M.DialogContentText>{message}</M.DialogContentText>
                    </M.DialogContent>
                    <M.DialogActions>
                        {okEnabled && <M.Button color="error" sx={{ textTransform: 'none' }} onClick={() => handleClose(true)}>{okLabel}</M.Button>}
                        {cancelEnabled && <M.Button sx={{ textTransform: 'none' }} onClick={() => handleClose(false)}>{cancelLabel}</M.Button>}
                    </M.DialogActions>
                </M.Dialog>
            );
        };
        root.render(createElement(InnerDialog));
    })
);