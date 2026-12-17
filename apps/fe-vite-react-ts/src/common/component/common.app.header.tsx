import { AppBar, Box } from "@mui/material";
import React from "react";
import { CommonAppHeaderMenu } from "./common.app.header.menu";
import type { CommonAppMenuItem } from "./common.app.menu.item";

interface CommonAppHeaderProps {
    headerHeight: number;
    headerMenuItems?: CommonAppMenuItem[];
    manageMenuItems?: CommonAppMenuItem[];
    mobileWidth?: number;
    userId?: string;
}

export const CommonAppHeader: React.FC<CommonAppHeaderProps> = (
    props: CommonAppHeaderProps,
) => {
    return (
        <AppBar
            sx={{
                background:
                    "linear-gradient(to right, #1b8466 0%, #125a46 100%)",
                color: "#ffffff",
                display: "flex",
                flexDirection: "row",
                alignItems: "center",
                padding: "0 8px",
                gap: 1,
                boxShadow: "none",
                borderBottom: "2px solid #1c4a30",
                flexWrap: "nowrap",
                overflowX: "auto",
            }}
        >
            <Box
                sx={{
                    display: "flex",
                    alignItems: "center",
                    gap: 1,
                    flexShrink: 0,
                    flexGrow: 1,
                }}
            >
                <CommonAppHeaderMenu
                    headerHeight={props.headerHeight}
                    headerMenuItems={props.headerMenuItems}
                    mobileWidth={props.mobileWidth}
                    sx={{ gap: 0 }}
                />
            </Box>
            <Box
                sx={{
                    display: "flex",
                    alignItems: "center",
                    gap: 0,
                    flexShrink: 0,
                    minWidth: 0,
                }}
            >
                <CommonAppHeaderMenu
                    headerHeight={props.headerHeight}
                    headerMenuItems={props.manageMenuItems}
                    mobileWidth={props.mobileWidth}
                    sx={{ gap: 0 }}
                />
            </Box>
        </AppBar>
    );
};
