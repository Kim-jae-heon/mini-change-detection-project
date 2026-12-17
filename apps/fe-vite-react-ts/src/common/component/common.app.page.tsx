import React, { useEffect } from 'react';
import { Box } from '@mui/material';
import { CommonAppHeader } from './common.app.header';
import type { CommonAppMenuItem } from './common.app.menu.item';

interface CommonAppPageProps {
    pageTitle?: string;
    headerHeight?: number;
    headerMenuItems?: CommonAppMenuItem[];
    manageMenuItems?: CommonAppMenuItem[];
    mobileWidth?: number;
    userId?: string;
    body?: React.ReactNode;
}

export const CommonAppPage: React.FC<CommonAppPageProps> = (props: CommonAppPageProps) => {

    const headerHeight = props.headerHeight ?? 48;

    useEffect(() => {
        if (props.pageTitle) {
            document.title = props.pageTitle;
        }
    }, [props.pageTitle]);

    return (
        <Box sx={{ width: '100%', display: 'flex', flexDirection: 'column', minHeight: '100vh', }}>
            <Box sx={{ width: '100%', height: `${headerHeight}px` }}>
                <CommonAppHeader
                    headerHeight={headerHeight}
                    headerMenuItems={props.headerMenuItems}
                    manageMenuItems={props.manageMenuItems}
                    mobileWidth={props.mobileWidth}
                    userId={props.userId}
                />
            </Box>
            <Box sx={{ width: '100%', height: `calc(100vh - ${headerHeight}px)`, overflow: 'auto' }}>
                {props.body}
            </Box>
        </Box>
    );

};
