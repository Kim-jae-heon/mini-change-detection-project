
export const ADM_ASSET_LIST_HEADERS = [
    { label: "순서", align: "center" },
    { label: "파일명 (생성일시)", align: "center" },
    { label: "진행도", align: "center" },
    { label: "결과", align: "center" },
    { label: "삭제", align: "center" },
] as const;

export const ADM_DETECTION_RESULT_HEADERS = [
    { label: 'PNU', align: 'center' },
    { label: '주소', align: 'center' },
    { label: '이전연도', align: 'center' },
    { label: '이후연도', align: 'center' },
    { label: '차수', align: 'center' },
    { label: '변화', align: 'center' },
    { label: '정확도', align: 'center' },
    { label: '변화코드', align: 'center' },
    { label: '이전클래스', align: 'center' },
    { label: '이전정확도', align: 'center' },
    { label: '이후클래스', align: 'center' },
    { label: '이후정확도', align: 'center' },
    { label: 'PNU면적', align: 'center' },
    { label: '탐지면적', align: 'center' },
    { label: 'PNU탐지중첩면적', align: 'center' },
] as const;

export const ADM_PAGINATION = {
    DEFAULT_ROWS_PER_PAGE: 10,
    ROWS_PER_PAGE_OPTIONS: [],
    RESULT_DEFAULT_ROWS_PER_PAGE: 10,
    RESULT_ROWS_PER_PAGE_OPTIONS: [],
} as const;
