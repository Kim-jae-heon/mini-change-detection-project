package com.innopam.kcd.cdi.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ChnDetectExcnStep {

    NONE        (0, "none",        "없음",     0,   0),
    READY       (1, "ready",       "준비",     5,   5),
    LOAD        (2, "load",        "입력",    50,  50),
    MPNG        (3, "mpng",        "매핑",    60,  60),
    NAT_PROP    (6, "nat_prop",    "국유재산",   75,  75),
    DONE        (4, "done",        "완료",     100, 100),
    UPLOAD_DONE (5, "UPLD_DONE", "업로드완료", 0, 70);

    private final int code;
    private final String id;
    private final String name;
    private final int pgrtStep;
    private final int pgrt;

    public static ChnDetectExcnStep FromCode(int code) {
        for (ChnDetectExcnStep step : ChnDetectExcnStep.values()) {
            if (step.getCode() == code) {
                return step;
            }
        }
        return NONE;
    }

    public static ChnDetectExcnStep FromId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return NONE;
        }
        try {
            return ChnDetectExcnStep.valueOf(id.toUpperCase());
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
