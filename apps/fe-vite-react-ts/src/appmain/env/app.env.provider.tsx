import { createContext, useContext, useEffect, useState } from 'react';
import { appConst } from '../app/app.const';
import { appEnv } from './app.env';

const AppEnvContext = createContext({
    isReady: false,
    appMode: 'dev',
    isDev: true,
    apiServer: '',
    imgServer: '',
});

export const useAppEnvContext = () => useContext(AppEnvContext);

export const AppEnvProvider = ({ children }: { children: React.ReactNode }) => {

    const [envState, setEnvState] = useState({
        isReady: false ,
        appMode: 'dev',
        isDev: true,
        apiServer: '',
        imgServer: '',
    });
    const env = appEnv.useInitEnv(appConst.APP.ENV_JSON_PATH);

    useEffect(() => {
        if (env && env.apps?.urlApiServer) {
            setEnvState({
                isReady: true,
                appMode: env.common?.mode || env.global?.mode || 'dev',
                isDev: env.common?.mode === 'dev' || env.global?.mode === 'dev',
                apiServer: env.apps.urlApiServer,
                imgServer: env.apps.urlImgServer || '',
            });
            return;
        } else {
            setEnvState({
                isReady: false,
                appMode: 'dev',
                isDev: true,
                apiServer: '',
                imgServer: '',
            });
        }
    }, [env]);

    return (
        <AppEnvContext.Provider value={envState}>
            {children}
        </AppEnvContext.Provider>
    );

};
