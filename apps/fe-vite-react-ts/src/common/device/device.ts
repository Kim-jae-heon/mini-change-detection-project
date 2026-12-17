import { useMediaQuery } from "@mui/material";

export const device = {

    KIND: {
        DESKTOP: 'desktop',
        MOBILE: 'mobile',
    } as const,

    isMobile: (): boolean => {
        const userAgent = navigator.userAgent || navigator.vendor || (window as any).opera;
        return /android|iphone|ipad|ipod|opera mini|iemobile|wpdesktop|blackberry|webos|windows phone/i.test(userAgent.toLowerCase());
    },

    getWidth:  (): number => { return window.innerWidth  || document.documentElement.clientWidth  || document.body.clientWidth;  },
    getHeight: (): number => { return window.innerHeight || document.documentElement.clientHeight || document.body.clientHeight; },

    checkWidth: (min: number, max: number): boolean => {
        const ret = useMediaQuery(`(min-width:${min}px) and (max-width:${max}px)`);
        return ret as boolean;
    },

    checkMinWidth: (min: number): boolean => {
        const ret = useMediaQuery(`(min-width:${min}px)`);
        return ret as boolean;
    },

    checkMaxWidth: (max: number): boolean => {
        const ret = useMediaQuery(`(max-width:${max}px)`);
        return ret as boolean;
    },

};
