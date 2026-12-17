export interface CommonAppMenuItem {
    icon: React.ReactNode;
    path?: string;
    label: string;
    title?: string;
    onClick?: () => void;
}
