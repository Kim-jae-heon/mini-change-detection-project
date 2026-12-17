import type { RouterData } from '../../common/router/router.data';
import { appConst } from './app.const';
import { PageAdm } from '../../kcd/cdi/adm/page.adm';

export const routerData: RouterData[] = [
    { path: appConst.ROUTER.ROOT, element: <PageAdm /> },
    { path: appConst.ROUTER.PAGE.HOME.path, element: <PageAdm /> },
    { path: appConst.ROUTER.PAGE.ADM.path, element: <PageAdm /> },
];
