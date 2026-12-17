import { useNavigate } from 'react-router-dom';
import { Box, IconButton, Typography, type SxProps } from '@mui/material';
import type { IconButtonColor, IconButtonSize } from '../types/types';

interface CommonIconButtonProps {
    sx?: SxProps;
    icon?: React.ReactNode;
    color?: IconButtonColor;
    size?: IconButtonSize;
    title?: string;
    label?: string;
    labelShow?: boolean;
    labelColor?: string;
    path?: string;
    onClick?: () => void;
}

export const CommonIconButton: React.FC<CommonIconButtonProps> = (props: CommonIconButtonProps) => {

    const navigate = useNavigate();

    const baseSx: SxProps = {
        display: 'flex',
        flexDirection: 'row',
        alignItems: 'center',
        justifyContent: 'center',
    };

    const mergedSx: SxProps = Array.isArray(props.sx) ? [baseSx, ...props.sx] : [baseSx, props.sx ?? {}];
    const color = props.color ?? 'inherit';
    const size = props.size ?? 'small';
    const labelColor = props.labelColor ?? 'inherit';
    const path = props.path;

    const handleClick = (e: React.MouseEvent) => {
        if (e.button === 0) {
            if (path) {
                navigate(path);
            }
            props.onClick?.();
        } else if (e.button === 1) {
            if (path) {
                window.open(path, '_blank');
            }
        }
    };

    return (
        <Box sx={mergedSx}>
            <IconButton
                color={color}
                size={size}
                title={props.title}
                sx={{ textTransform: 'none', gap: 1 }}
                onMouseDown={(e: React.MouseEvent) => {
                    handleClick(e);
                }}
            >
                {props.icon}
                {props.labelShow && props.label && <Typography color={labelColor}>{props.label}</Typography>}
            </IconButton>
        </Box>
    );

}
