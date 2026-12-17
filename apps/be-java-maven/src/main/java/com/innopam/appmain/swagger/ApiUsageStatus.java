package com.innopam.appmain.swagger;

/**
 * API 사용 여부 상태.
 *
 * <p>사용처 분석 결과에 따라 각 API에 부여한다. Swagger UI에서는
 * {@code ApiUsage} 어노테이션과 {@link ApiUsageCustomizer}를 통해
 * 설명(description) 앞에 상태 배지가 노출된다.
 */
public enum ApiUsageStatus {

    /** 실제 호출처가 확인된 API. */
    USED("✅ 사용중", "green"),

    /** 실제 호출처가 확인되지 않은 API. */
    UNUSED("⚠️ 미사용", "red"),

    /** 외부 시스템(다비오/국유인 등)에서 호출되는 API. */
    EXTERNAL("🔗 외부 사용", "blue");

    private final String label;
    private final String color;

    ApiUsageStatus(String label, String color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public String getColor() {
        return color;
    }
}
