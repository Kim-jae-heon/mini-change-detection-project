package com.innopam.appmain.swagger;

import java.lang.reflect.Method;

import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.web.method.HandlerMethod;

import io.swagger.v3.oas.models.Operation;

/**
 * {@link ApiUsage} 어노테이션을 읽어 Swagger UI에 사용 여부 배지와 요약 설명을 반영한다.
 *
 * <ul>
 *   <li>description 앞부분에 사용 여부 배지를 삽입</li>
 *   <li>summary 가 지정되어 있으면 operation summary 로 설정 (Swagger UI에서 경로 옆에 표시)</li>
 * </ul>
 */
public class ApiUsageCustomizer implements GlobalOperationCustomizer {

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        if (operation == null || handlerMethod == null) {
            return operation;
        }
        Method method = handlerMethod.getMethod();
        ApiUsage usage = method.getAnnotation(ApiUsage.class);
        if (usage == null) {
            return operation;
        }

        if (!usage.summary().isBlank()) {
            operation.setSummary(usage.summary());
        }

        String badge = "**" + usage.status().getLabel() + "**";
        String origin = operation.getDescription();
        operation.setDescription(origin == null || origin.isBlank()
            ? badge
            : badge + "\n\n" + origin);

        return operation;
    }
}
