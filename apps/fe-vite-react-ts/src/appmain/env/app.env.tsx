import { useEffect } from 'react';
import { create } from "zustand";
import { defaultEnv, Env } from "../../common/env/env";

export interface AppEnv extends Env {
    apps?: {
        appLang?: string;
        appTitle?: string;
        urlApiServer?: string;
        urlImgServer?: string;
    };
};

type AppEnvStore = {
    env: AppEnv;
    setEnv: (env: AppEnv) => void;
};

export const useAppEnvStore = create<AppEnvStore>((set) => ({
    env: defaultEnv,
    setEnv: (env: AppEnv) => set({ env }),
}));

export const appEnv = {

    apiServer: (): string => {
        const env = useAppEnvStore.getState().env;
        return env.apps?.urlApiServer || '';
    },

    imgServer: (): string => {
        const env = useAppEnvStore.getState().env;
        return env.apps?.urlImgServer || '';
    },

    readEnv : async (envJsonPathname: string): Promise<AppEnv> => {
        const baseEnv = await Env.readEnv(envJsonPathname);
        if (!baseEnv) {
            console.warn(`[appEnv.readEnv] env.json not loaded: ${envJsonPathname}`);
            return {} as AppEnv;
        }
        const env = baseEnv as AppEnv;
        if (env.apps) {
            env.apps.urlApiServer = env.apps.urlApiServer
            env.apps.urlImgServer = env.apps.urlImgServer
        }
        return env;
    },

    useInitEnv : (envJsonPathname: string): AppEnv => {
        const env = useAppEnvStore((state: AppEnvStore) => state.env);
        const setEnv = useAppEnvStore((state: AppEnvStore) => state.setEnv);
        useEffect(() => {
            const getEnvJson = async () => {
                const newEnv = await appEnv.readEnv(envJsonPathname);
                console.log('appEnv', newEnv);
                setEnv(newEnv);
            };
            getEnvJson();
        }, [setEnv, envJsonPathname]);

        return env as AppEnv;
    }

}
