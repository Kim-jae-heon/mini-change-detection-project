import { Box, type SxProps } from '@mui/material';
import { device } from '../device/device';
import { CommonIconButton } from './common.icon.button';
import type { CommonAppMenuItem } from './common.app.menu.item';

interface CommonAppHeaderMenuProps {
    headerHeight: number;
    headerMenuItems?: CommonAppMenuItem[];
    mobileWidth?: number;
    sx?: SxProps;
}

export const CommonAppHeaderMenu: React.FC<CommonAppHeaderMenuProps> = (props: CommonAppHeaderMenuProps) => {

    const baseSx: SxProps = {
        height: `${props.headerHeight}px`,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 0,
    };

    const mergedSx: SxProps = Array.isArray(props.sx) ? [baseSx, ...props.sx] : [baseSx, props.sx ?? {}];

    const isMobile = device.isMobile();
    const checkMaxWidth = props.mobileWidth && device.checkMaxWidth(props.mobileWidth);
    const labelShow = (!isMobile && !checkMaxWidth) || (isMobile && !checkMaxWidth);

    return (
        <Box sx={mergedSx}>
            {props.headerMenuItems?.map(item => (
                <CommonIconButton
                    key={item.path}
                    icon={item.icon}
                    path={item.path}
                    label={item.label}
                    labelShow={labelShow}
                    title={item.title}
                    onClick={item.onClick}
                />
            ))}
        </Box>
    );

}
