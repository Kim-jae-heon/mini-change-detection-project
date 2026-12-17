import ApartmentTwoToneIcon from "@mui/icons-material/ApartmentTwoTone";
import React from "react";
import { CommonAppPage } from "../../common/component/common.app.page";
import { appConst } from "./app.const";

interface AppPageProps {
    pageTitle?: string;
    body?: React.ReactNode;
}
export const AppPage: React.FC<AppPageProps> = (props: AppPageProps) => {
    // const env = useAppEnvContext();

    // const requireApiServer = (): string | null => {
    //     if (!env.apiServer) {
    //         alert("API 서버가 설정되지 않았습니다.");
    //         return null;
    //     }
    //     return env.apiServer;
    // };

    // const handleLrmSyncFrom = async () => {
    //     const apiServer = requireApiServer();
    //     if (!apiServer) return;
    //     const lrmSyncYmd = window.prompt(
    //         "LRM Sync YMD (YYYYMMDD)를 입력하세요.",
    //     );
    //     if (!lrmSyncYmd) return;
    //     const ok = window.confirm(`LRM Sync-From 실행: ${lrmSyncYmd}`);
    //     if (!ok) return;
    //     const response = await apisLrm.lrmContSyncFrom(apiServer, lrmSyncYmd);
    //     if (response.success) {
    //         alert("LRM Sync-From 요청이 완료되었습니다.");
    //     } else {
    //         alert(response.message || "LRM Sync-From 요청 실패");
    //     }
    // };

    // const handleNatPropChange = async () => {
    //     const apiServer = requireApiServer();
    //     if (!apiServer) return;
    //     const chnDtctMstId = window.prompt("CHN Detect Mst ID를 입력하세요.");
    //     if (!chnDtctMstId) return;
    //     const ok = window.confirm(`국유재산 변동 처리 실행: ${chnDtctMstId}`);
    //     if (!ok) return;
    //     const response = await apisChn.chnDetectMastProcessNatPropChange(
    //         apiServer,
    //         chnDtctMstId,
    //     );
    //     if (response.success) {
    //         alert("국유재산 변동 처리 요청이 완료되었습니다.");
    //     } else {
    //         alert(response.message || "국유재산 변동 처리 요청 실패");
    //     }
    // };

    const headerMenuItems = [
        {
            icon: <ApartmentTwoToneIcon />,
            path: appConst.ROUTER.PAGE.ADM.path,
            label: appConst.ROUTER.PAGE.ADM.label,
            title: appConst.ROUTER.PAGE.ADM.name,
        },
    ];

    // const manageMenuItems: any[] = [
    //     {
    //         icon: <SyncTwoToneIcon />,
    //         label: 'LRM Sync',
    //         title: 'POST /chn/lrm/{lrmSyncYmd}/sync-from',
    //         onClick: handleLrmSyncFrom,
    //     },
    //     {
    //         icon: <ChangeCircleTwoToneIcon />,
    //         label: 'Nat Prop',
    //         title: 'POST /chn/mast/process/nat-prop-change',
    //         onClick: handleNatPropChange,
    //     },
    // ];

    return (
        <CommonAppPage
            pageTitle={props.pageTitle}
            headerHeight={appConst.UI.HEADER_HEIGHT}
            headerMenuItems={headerMenuItems}
            manageMenuItems={[]}
            mobileWidth={appConst.UI.MOBILE_WIDTH}
            userId={"GUEST"}
            body={props.body}
        />
    );
};
