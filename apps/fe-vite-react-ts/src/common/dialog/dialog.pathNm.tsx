import { Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, TextField } from '@mui/material';
import { createElement, useState } from 'react';

export interface DialogPathNmProps {
    title?: string;
    pathNm?: string;
}

export const dialogPathNm = (props: DialogPathNmProps) => (
    new Promise<string | undefined>(async (resolve) => {
        const {
            title = 'Pathname',
        } = props;

        const { createRoot } = await import('react-dom/client');
        const container = document.createElement('div');
        document.body.appendChild(container);
        const root = createRoot(container);
        const InnerDialog: React.FC = () => {
            const [pathNm, setPathNm] = useState<string>(props.pathNm || '');
            const [open, setOpen] = useState(true);
            const handleClose = (result?: string) => {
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
                <Dialog
                    fullWidth
                    open={open}
                    onClose={(e, reason) => {
                        if (e) { /* for no-warning */ }
                        if (reason === 'backdropClick') return;
                        if (reason === 'escapeKeyDown') return;
                        handleClose(undefined);
                    }}
                    disableRestoreFocus
                    disableEnforceFocus
                    keepMounted={false}
                >
                    <DialogTitle>{title}</DialogTitle>
                    <DialogContent>
                        <Box sx={{ gap: 0, width: '100%', display: 'flex', flexDirection: 'column' }} >
                            <Box sx={{ gap: 0, width: '100%', display: 'flex', flexDirection: 'column', alignItems: 'center' }} >
                                <Box sx={{ width: '100%' }}>
                                    <TextField id='pathNm' fullWidth required
                                        margin={'dense'} size={'small'} variant={'outlined'}
                                        color='primary'
                                        label='pathNm'
                                        value={pathNm || ''}
                                        placeholder={'pathname'}
                                        onChange={(e) => { setPathNm(e.target.value); }}
                                    />
                                </Box>
                            </Box>
                        </Box>
                    </DialogContent>
                    <DialogActions>
                        <Button color='primary' sx={{ textTransform: 'none' }} onClick={() => handleClose(pathNm)}>OK</Button>
                        <Button color='primary' sx={{ textTransform: 'none' }} onClick={() => handleClose(undefined)}>Cancel</Button>
                    </DialogActions>
                </Dialog>
            );
        };
        root.render(createElement(InnerDialog));
    })
);