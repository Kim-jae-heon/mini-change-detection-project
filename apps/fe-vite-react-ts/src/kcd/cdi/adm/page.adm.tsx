import { useSearchParams } from 'react-router-dom';
import { AppPage } from '../../../appmain/app/app.page';
import { appConst } from '../../../appmain/app/app.const';
import { BodyAdm } from './BodyAdm';

export const PageAdm: React.FC = () => {
    const [searchParams] = useSearchParams();
    const reqEpno = searchParams.get('reqEpno') || 'guest';

    return (
        <AppPage
            pageTitle={appConst.ROUTER.PAGE.ADM.name + ' - Home'}
            body={
                <BodyAdm reqEpno={reqEpno} />
            }
        />
    );

};
