package com.innopam.appmain.swagger;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API 사용 여부와 요약 설명을 표시하는 어노테이션.
 *
 * <p>컨트롤러 핸들러 메서드에 부여하며, {@link ApiUsageCustomizer}가 이를 읽어
 * Swagger UI에 다음 두 가지를 노출한다.
 * <ul>
 *   <li>operation description 앞부분의 사용 여부 배지</li>
 *   <li>operation summary (Swagger UI에서 경로 옆에 표시되는 한 줄 요약)</li>
 * </ul>
 *
 * <pre>{@code
 * @ApiUsage(status = ApiUsageStatus.USED, summary = "탐지 마스터 목록 조회")
 * @GetMapping("/adm/list")
 * ...
 * }</pre>
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiUsage {

    /** 사용 여부 상태. */
    ApiUsageStatus status();

    /** Swagger UI 경로 옆에 표시되는 한 줄 요약 설명. */
    String summary() default "";
}
