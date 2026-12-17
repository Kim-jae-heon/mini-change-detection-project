import { dialogOkCancel } from "./dialog.ok.cancel";

export interface DialogOkProps {
    title?: string;
    message: string;
    okEnabled?: boolean;
    okLabel?: string;
}

export const dialogOk = (props: DialogOkProps) => dialogOkCancel({
    title: props.title,
    message: props.message,
    okEnabled: props.okEnabled,
    okLabel: props.okLabel,
    cancelEnabled: false,
});