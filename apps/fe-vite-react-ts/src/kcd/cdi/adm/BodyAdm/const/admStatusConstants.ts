
export const EXCN_STEP = {
    NONE: 'none',
    DONE: 'done',
} as const;

export const CHANGE_YN = {
    YES: 'Y',
    NO: 'N',
} as const;

export const ADM_CONFIG = {
    POLLING_INTERVAL: 2000,
    MAX_RETRIES: 10,
    RETRY_DELAY: 500,
} as const;

export const ADM_FILE_CONFIG = {
    ACCEPT_EXTENSIONS: '.xlsx, .xls',
    UPLOAD_INPUT_ID: 'upload-file-input',
} as const;
