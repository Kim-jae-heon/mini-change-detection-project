const HOME = '/kcd';

export const appConst = {

    APP: {
        NAME: 'KCD CDI System',
        ENV_JSON_PATH: `${import.meta.env.BASE_URL}config/env.json`,
    } as const,

    USERID: {
        SYSTEM: 'SYSTEM',
    } as const,

    ROUTER: {
        ROOT: '/',
        PAGE: {
            HOME: { path: HOME, label: '홈', name: '홈' },
            SIGNIN: { path: `${HOME}/signin`, label: '로그인', name: '로그인' },
            ADM: { path: `${HOME}/adm`, label: '행정재산', name: '행정재산' },
        } as const,
    } as const,

    UI: {
        HEADER_HEIGHT: 48,
        MOBILE_WIDTH: 600,
    } as const,

};
