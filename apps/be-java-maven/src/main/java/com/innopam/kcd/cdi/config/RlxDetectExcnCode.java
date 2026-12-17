package com.innopam.kcd.cdi.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RlxDetectExcnCode {

    NONE                (0, "none",             "없음" ),
    SYNC_FROM_ORACLE    (1, "sync_from_oracle", "TBL 가져오기" ),
    PNU_CHNDTCT_MPNG    (2, "pnu_chndtct_mpng", "PNU 탐지매핑" ),
    SYNC_INTO_ORACLE    (3, "sync_into_oracle", "TBL 내보내기" ),
    SYNC_INTO_GEOSVR    (4, "sync_into_geosvr", "SHP 내보내기" );

    private final int code;
    private final String id;
    private final String name;

    public static RlxDetectExcnCode FromCode(int code) {
        for (RlxDetectExcnCode step : RlxDetectExcnCode.values()) {
            if (step.getCode() == code) {
                return step;
            }
        }
        return NONE;
    }

    public static RlxDetectExcnCode FromCode(String code) {
        return FromCode(Integer.parseInt(code));
    }

    public static RlxDetectExcnCode FromId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return NONE;
        }
        try {
            return RlxDetectExcnCode.valueOf(id.toUpperCase());
        } catch (IllegalArgumentException e) {
            return NONE;
        }
    }

    public static int GetCode(String id) {
        return FromId(id).getCode();
    }

    public static String GetName(String id) {
        return FromId(id).getName();
    }

}