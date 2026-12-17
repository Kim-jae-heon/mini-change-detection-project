package com.innopam.kcd.cdi.exception;

import lombok.Getter;
import com.innopam.kcd.cdi.config.CdiApiCode;

@Getter
public class CdiException extends RuntimeException {
    private final int code;
    private final String message;

    public CdiException(CdiApiCode code) {
        super(code.getMsg());
        this.code = code.getCode();
        this.message = code.getMsg();
    }

    public CdiException(CdiApiCode code, String message) {
        super(message);
        this.code = code.getCode();
        this.message = message;
    }

}
