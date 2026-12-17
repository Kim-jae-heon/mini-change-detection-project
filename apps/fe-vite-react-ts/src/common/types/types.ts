import type {
    ButtonPropsColorOverrides,
    ButtonPropsSizeOverrides,
    ButtonPropsVariantOverrides,
    CheckboxPropsColorOverrides,
    CheckboxPropsSizeOverrides,
    IconButtonPropsColorOverrides,
    IconButtonPropsSizeOverrides,
    TextFieldPropsColorOverrides,
    TextFieldPropsSizeOverrides,
    TypographyPropsColorOverrides
} from "@mui/material";
import type { OverridableStringUnion } from '@mui/types';

export type AlignType = 'right' | 'left' | 'center' | 'justify' | 'inherit';

export type ButtonColor   = OverridableStringUnion<"inherit" | "primary" | "secondary" | "success" | "warning" | "error" | "info", ButtonPropsColorOverrides> | undefined;
export type ButtonSize    = OverridableStringUnion<"medium" | "large" | "small", ButtonPropsSizeOverrides> | undefined;
export type ButtonVariant = OverridableStringUnion<"text" | "outlined" | "contained", ButtonPropsVariantOverrides> | undefined;

export type CheckBoxColor = OverridableStringUnion<"primary" | "secondary" | "success" | "warning" | "error" | "info" | "default", CheckboxPropsColorOverrides> | undefined;
export type CheckBoxSize  = OverridableStringUnion<"medium" | "large" | "small", CheckboxPropsSizeOverrides> | undefined;

export type IconButtonColor = OverridableStringUnion<"inherit" | "primary" | "secondary" | "success" | "warning" | "error" | "info" | "default", IconButtonPropsColorOverrides> | undefined;
export type IconButtonSize  = OverridableStringUnion<"medium" | "large" | "small", IconButtonPropsSizeOverrides> | undefined;

export type TextColor   = OverridableStringUnion<"primary" | "secondary" | "success" | "warning" | "error" | "info", TextFieldPropsColorOverrides> | undefined;
export type TextSize    = OverridableStringUnion<"medium" | "small", TextFieldPropsSizeOverrides> | undefined;
export type TextType    = React.InputHTMLAttributes<unknown>['type'];   // 'text' | 'password' | 'email' | 'number' | ...
export type TextVariant = OverridableStringUnion<"filled" | "outlined" | "standard", TextFieldPropsSizeOverrides> | undefined;

export type TypoColor   = (string & {}) | OverridableStringUnion<"primary" | "secondary" | "success" | "warning" | "error" | "info" | "textPrimary" | "textSecondary" | "textDisabled", TypographyPropsColorOverrides> | undefined;
