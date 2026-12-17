import { createTheme } from '@mui/material/styles';

export const APP_GRAY_COLORS = {
    G900: '#1a1a1a',
    G800: '#3d3d3d',
    G700: '#5c5c5c',
    G500: '#8c8c8c',
    G300: '#c0c0c0',
    G200: '#d0d0d0',
    G100: '#ececec',
    WHITE: '#FFFFFF',
} as const;

export const APP_GREEN_COLORS = {
    G900: '#0d2b1a',
    G800: '#1c4a30',
    G700: '#2e6b47',
    G600: '#3a845a',
    G500: '#4a9a6a',
    G300: '#a8d5b8',
    G100: '#e8f5ee',
    WHITE: '#FFFFFF',
} as const;

export const appTheme = createTheme({
    shape: {
        borderRadius: 0,
    },
    palette: {
        mode: 'light',
        primary: {
            main: APP_GREEN_COLORS.G700,
            dark: APP_GREEN_COLORS.G800,
            light: APP_GREEN_COLORS.G100,
            contrastText: '#FFFFFF',
        },
        secondary: {
            main: APP_GRAY_COLORS.G500,
            dark: APP_GRAY_COLORS.G700,
            light: APP_GRAY_COLORS.G100,
            contrastText: APP_GRAY_COLORS.G900,
        },
        text: {
            primary: APP_GRAY_COLORS.G900,
            secondary: APP_GRAY_COLORS.G700,
        },
        background: {
            default: '#f4f5f4',
            paper: '#FFFFFF',
        },
        divider: APP_GRAY_COLORS.G200,
    },
    typography: {
        fontFamily: 'Pretendard, Noto Sans KR, Apple SD Gothic Neo, Malgun Gothic, sans-serif',
    },
});
