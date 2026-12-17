import { useEffect } from "react";
import { useNavigate } from "react-router-dom";

export const appSignin = {

    KEY: {
        TOKEN: 'token',
        USERID: 'userId',
        PASSWD: 'passwd',
    } as const,

    getToken: (): string => { return localStorage.getItem(appSignin.KEY.TOKEN) || ''; },
    getTokenValue: (name: string): string => {
        const token = appSignin.getToken();
        if (token) {
            const begIdx = token.indexOf(name + '=') + (name + '=').length;
            const endIdx = token.indexOf(';', begIdx);
            return endIdx !== -1 ? token.substring(begIdx, endIdx) : token.substring(begIdx);
        }
        return '';
    },

    getUserId: (): string => { return appSignin.getTokenValue(appSignin.KEY.USERID); },
    getPasswd: (): string => { return appSignin.getTokenValue(appSignin.KEY.PASSWD); },

    setToken: (v?: string): void => { v && localStorage.setItem(appSignin.KEY.TOKEN, v); },
    setUserId: (v?: string): void => { v && localStorage.setItem(appSignin.KEY.USERID, v); },
    setPasswd: (v?: string): void => { v && localStorage.setItem(appSignin.KEY.PASSWD, v); },

    clearSignin: (): void => {
        localStorage.removeItem(appSignin.KEY.TOKEN);
        localStorage.removeItem(appSignin.KEY.USERID);
        localStorage.removeItem(appSignin.KEY.PASSWD);
    },

    setSignin: ({ token, userId, passwd }: { token: string, userId?: string, passwd?: string }): void => {
        appSignin.setToken(token);
        appSignin.setUserId(userId);
        appSignin.setPasswd(passwd);
    },

    check: (): boolean => {
        const token = appSignin.getToken();
        // check token validity here if needed
        return !!token;
    },

    checkAndSignin: (apiServer?: string, gotoIfSuccess?: string, gotoIfFailure?: string, autoSignin?: boolean, skip?: boolean): boolean => {
        const navigate = useNavigate();
        useEffect(() => {
            if (skip) return;

            const handleAutoSignin = async () => {
                const url = apiServer || 'apiServer';
                const userId = appSignin.getUserId();
                const passwd = appSignin.getPasswd();
                if (url && userId && passwd) {
                    // const response = await appApi.signin(apiServer, userId, passwd, autoSignin);
                    // if (response) {
                    //     const token = response.result;
                    //     appSignin.setSignin({ token, userId, passwd, autoSignin: autoSignin || false });
                    //     gotoIfSuccess && navigate(gotoIfSuccess);
                    // }
                    const token = 'userId=admin;passwd=admin123;';
                    appSignin.setSignin({ token, userId, passwd });
                    gotoIfSuccess && navigate(gotoIfSuccess);
                }
            }
            const signin = appSignin.check();
            if (!signin) {
                if (autoSignin) {
                    handleAutoSignin();
                }
                gotoIfFailure && navigate(gotoIfFailure);
            }
        }, [skip]); // Added skip to dependency array

        if (skip) return true;
        return appSignin.check();
    },

}
