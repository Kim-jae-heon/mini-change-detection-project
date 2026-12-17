import { Routes, Route } from "react-router-dom";
import { routerData as appRouterData } from './router.data';

export const AppRoutes = () => {
    return (
        <Routes>
            {appRouterData.map(router => ( <Route key={router.path} path={router.path} element={router.element} /> ))}
        </Routes>
    );
}
