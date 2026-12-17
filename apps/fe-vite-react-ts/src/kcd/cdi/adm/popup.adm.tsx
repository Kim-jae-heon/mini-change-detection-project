import React from 'react';
import { useSearchParams } from 'react-router-dom';
import { BodyAdm } from './BodyAdm';

export const PageAdm: React.FC = () => {
    const [searchParams] = useSearchParams();

    // param epno ,ip
    const reqEpno = searchParams.get('epno') || '123456';

    return (
        <BodyAdm
            reqEpno={reqEpno}
        />
    );

};
