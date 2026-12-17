import React from "react";
import { apisAdm } from "../../apis.adm";
import { useAppEnvContext } from "../../../../../appmain/env/app.env.provider";
import type { DtoAdmPnuDetectMast } from "../../../dto/dto.adm.pnu.detect.mast";
import { ADM_CONFIG } from "../const";

export default function useLoadDataHook({
    setDataAdmList,
    reqEpno
}: {
    setDataAdmList: React.Dispatch<React.SetStateAction<DtoAdmPnuDetectMast[]>>;
    reqEpno: string;
}) {
    // table pagination을 위한 변수
    const [totalCount, setTotalCount] = React.useState(0);

    const env = useAppEnvContext();

    const onLoadData = React.useCallback(async (targetId?: string) => {
        try {
            if (!env.apiServer) return;

            let retryCount = 0;
            const maxRetries = ADM_CONFIG.MAX_RETRIES; // 서버 처리가 늦어질 수 있으므로 충분히 재시도

            while (retryCount < maxRetries) {
                const response = await apisAdm.getAdmList(env.apiServer, reqEpno);
                if (response.success) {
                    const result: DtoAdmPnuDetectMast[] = response.result || [];

                    // targetId가 지정되었는데 목록에 없다면 재시도
                    if (targetId) {
                        const exists = result.find(item => item.admDtctMstId === targetId);
                        if (!exists) {
                            retryCount++;
                            if (retryCount < maxRetries) {
                                // 0.5초 대기 후 재시도
                                await new Promise(resolve => setTimeout(resolve, ADM_CONFIG.RETRY_DELAY));
                                continue;
                            }
                        }
                    }

                    setDataAdmList(result);
                    setTotalCount(result.length);
                    break; // 찾았거나 재시도 횟수 끝남 -> 루프 종료
                } else {
                    setDataAdmList([]);
                    break;
                }
            }
        } catch (error) {
            console.error('ComboAdmDetectMast onLoadData error', error);
        }
    }, [env.apiServer, setDataAdmList, setTotalCount, reqEpno]);

    React.useEffect(() => {
        const load = async () => {
            await onLoadData();
        }
        load();
    }, [env.apiServer, onLoadData]);

    return {
        totalCount,
        onLoadData
    }
}