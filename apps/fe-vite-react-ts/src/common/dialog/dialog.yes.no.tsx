import { dialogOkCancel } from "./dialog.ok.cancel";

export interface DialogYesNoProps {
    title?: string;
    message: string;
    yesLabel?: string;
    noLabel?: string;
}

export const dialogYesNo = (props: DialogYesNoProps) => dialogOkCancel({
    title: props.title,
    message: props.message,
    okLabel: props.yesLabel || 'Yes',
    cancelLabel: props.noLabel || 'No',
});
