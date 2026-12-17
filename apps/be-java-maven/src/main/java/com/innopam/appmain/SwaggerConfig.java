package com.innopam.appmain;

import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.innopam.appmain.swagger.ApiUsage;
import com.innopam.appmain.swagger.ApiUsageCustomizer;
import com.innopam.appmain.swagger.ApiUsageStatus;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI myOpenAPI() {
        return new OpenAPI()
                .components(new Components())
                .info(new Info()
                        .title("API Documentation")
                        .version("1.0.0")
                        .description("Spring Boot API Documentation\n\n"
                                + "각 API 설명 앞의 배지는 사용처 분석 결과입니다. "
                                + "`✅ 사용중` = 프론트엔드 등 실제 호출처 확인, "
                                + "`🔗 외부 사용` = 외부 시스템(다비오/국유인)에서 호출, "
                                + "`⚠️ 미사용` = 호출처 미확인.")
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }

    /**
     * {@link ApiUsage} 어노테이션을 Swagger description에 반영한다.
     */
    @Bean
    public GlobalOperationCustomizer apiUsageCustomizer() {
        return new ApiUsageCustomizer();
    }

    /**
     * 사용 여부별 API 그룹. Swagger UI 상단 Groups 셀렉트에서 전환한다.
     */
    @Bean
    public GroupedOpenApi groupUsedApi() {
        return GroupedOpenApi.builder()
                .group("✅ 사용중 API")
                .pathsToMatch("/**")
                .addOpenApiMethodFilter(method -> {
                    ApiUsage usage = method.getAnnotation(ApiUsage.class);
                    return usage != null && usage.status() == ApiUsageStatus.USED;
                })
                .build();
    }

    @Bean
    public GroupedOpenApi groupExternalApi() {
        return GroupedOpenApi.builder()
                .group("🔗 외부 사용 API")
                .pathsToMatch("/**")
                .addOpenApiMethodFilter(method -> {
                    ApiUsage usage = method.getAnnotation(ApiUsage.class);
                    return usage != null && usage.status() == ApiUsageStatus.EXTERNAL;
                })
                .build();
    }

    @Bean
    public GroupedOpenApi groupUnusedApi() {
        return GroupedOpenApi.builder()
                .group("⚠️ 미사용 API")
                .pathsToMatch("/**")
                .addOpenApiMethodFilter(method -> {
                    ApiUsage usage = method.getAnnotation(ApiUsage.class);
                    return usage != null && usage.status() == ApiUsageStatus.UNUSED;
                })
                .build();
    }

    @Bean
    public GroupedOpenApi baseApi() {
        return GroupedOpenApi.builder()
                .group("All API")
                .pathsToMatch("/**")
                .build();
    }

    // ====================================================================================================

}
