import type { JSX } from 'react';

export interface RouterData {
    path: string;
    element: JSX.Element;
    label?: string;
}
