import React, { useEffect, useState } from 'react';
import { Box, FormControl, InputLabel, MenuItem, Select } from '@mui/material';
import { useAppEnvContext } from '../../../appmain/env/app.env.provider';
import { apisAdm } from './apis.adm';
import type { DtoAdmPnuDetectMast } from '../dto/dto.adm.pnu.detect.mast';

interface ComboAdmDetectMastProps {
    setSelected?: React.Dispatch<React.SetStateAction<DtoAdmPnuDetectMast | undefined>>;
    triggerReload?: boolean;
    reqEpno: string;
}

export const ComboAdmDetectMast: React.FC<ComboAdmDetectMastProps> = (props: ComboAdmDetectMastProps) => {

    const env = useAppEnvContext();

    const [data, setData] = useState<DtoAdmPnuDetectMast[]>([]);
    const [selected, setSelected] = useState<DtoAdmPnuDetectMast | undefined>(undefined);

    const onLoadData = async () => {
        try {
            if (!env.apiServer) return;
            const response = await apisAdm.getAdmList(env.apiServer, props.reqEpno);
            if (response.success) {
                const result = response.result || [];
                setData(result);
                // Optional: Select the first item by default if requested, or leave empty
                // if (result.length > 0) handleSetSelected(result[0]);
            } else {
                setData([]);
            }
        } catch (error) {
            console.error('ComboAdmDetectMast onLoadData error', error);
        }
    }

    useEffect(() => {
        const load = async () => {
            await onLoadData();
        }
        load();
    }, [env.apiServer, props.triggerReload]);

    const handleSetSelected = (item: DtoAdmPnuDetectMast | undefined) => {
        setSelected(item);
        props.setSelected?.(item);
    }

    return (
        <Box sx={{ m: 0, minWidth: 240 }}>
            <FormControl sx={{ width: '100%' }}>
                <InputLabel id='admDetectMast' size='small'>기존 업로드 목록</InputLabel>
                <Select id='admDetectMast' labelId='admDetectMast' size={'small'}
                    label={'기존 업로드 목록'}
                    value={selected?.admDtctMstId || ''}
                    onChange={(e) => {
                        const val = e.target.value;
                        if (!val) {
                            handleSetSelected(undefined);
                        } else {
                            handleSetSelected(data.find(item => item.admDtctMstId === val));
                        }
                    }}
                >
                    <MenuItem value="">
                        <em>선택 안함</em>
                    </MenuItem>
                    {data.map((item) => (
                        <MenuItem key={item.admDtctMstId} value={item.admDtctMstId}>
                            [{item.admDtctMstId}] {item.xlsxPthNm} ({item.crtDt})
                        </MenuItem>
                    ))}
                </Select>
            </FormControl>
        </Box>
    );

};
