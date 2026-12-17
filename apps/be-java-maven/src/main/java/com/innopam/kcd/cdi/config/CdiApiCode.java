package com.innopam.kcd.cdi.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CdiApiCode {

    NONE                        (0,         "none",                         "없음"),

    SUCCESS                     (200000,    "success",                      "Success"),
    FAILURE                     (400000,    "failure",                      "Failure"),
    ERROR                       (500000,    "error",                        "Error"),
    ERROR_UNAUTHORIZED          (401000,    "error_unauthorized",           "Unauthorized"),
    ERROR_FORBIDDEN             (403000,    "error_forbidden",              "Forbidden"),
    ERROR_NOT_FOUND             (404000,    "error_not_found",              "Not Found"),
    ERROR_TIMEOUT               (408000,    "error_timeout",                "Request Timeout"),
    ERROR_CONFLICT              (409000,    "error_conflict",               "Conflict"),
    ERROR_NETWORK               (500001,    "error_network",                "Network Error"),
    ERROR_SERVER                (500100,    "error_server",                 "Internal Server Error"),
    ERROR_SERVICE_UNAVAILABLE   (503000,    "error_service_unavailable",    "Service Unavailable"),
    ERROR_GATEWAY_TIMEOUT       (504000,    "error_gateway_timeout",        "Gateway Timeout"),

    ERR_DB                      (901000,    "err_db",                       "Database Error"),
    ERR_DATA_NOT_FOUND          (901001,    "err_data_not_found",           "Data Not Found"),
    ERR_DATA_DUPLICATE          (901002,    "err_data_duplicate",           "Data Already Exists"),
    ERR_FILE_IO                 (902000,    "err_file_io",                  "File I/O Error"),
    ERR_FILE_NOT_FOUND          (902001,    "err_file_not_found",           "File Not Found"),
    ERR_FILE_UPLOAD             (902002,    "err_file_upload",              "File Upload Failed"),
    ERR_FILE_DOWNLOAD           (902003,    "err_file_download",            "File Download Failed"),
    ERR_API_CALL                (903000,    "err_api_call",                 "API Call Error"),
    ERR_INTERNAL_LOGIC          (904000,    "err_internal_logic",           "Internal Logic Error"),
    ERR_BAD_REQUEST             (904001,    "err_bad_request",              "Bad Request"),
    ERR_UNKNOWN                 (999999,    "err_unknown",                  "Unknown Error");

    private final int code;
    private final String key;
    private final String msg;

    private static final CdiApiCode[] VALUES = values();

    public static CdiApiCode fromCode(int code) {
        for (CdiApiCode type : VALUES) {
            if (type.code == code) {
                return type;
            }
        }
        return NONE;
    }

    public static CdiApiCode fromKey(String key) {
        if (key == null || key.isEmpty()) {
            return NONE;
        }
        for (CdiApiCode type : VALUES) {
            if (type.key.equalsIgnoreCase(key)) {
                return type;
            }
        }
        return NONE;
    }
}
