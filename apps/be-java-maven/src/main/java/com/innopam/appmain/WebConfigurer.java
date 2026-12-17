package com.innopam.appmain;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebConfigurer implements WebMvcConfigurer {

    @Value("${app.config.be-env-json}")
    private String appConfigEnvJson;

    private final PackageConfig packageConfig;

    // ====================================================================================================

    @Bean
    public FilterRegistrationBean<?> corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        // config.setAllowedMethods(Arrays.asList("DELETE,GET,POST,PUT,OPTIONS,HEAD,PATCH,TRACE".split(",")));
        config.setAllowCredentials(true);

        List<String> origins = null;
        log.info("==================================================");
        if (origins == null || origins.isEmpty()) {
            if (packageConfig.isPrd()) {
                log.info("load cors.origin from: '" + appConfigEnvJson + "'");
                origins = loadOriginList();
            }
        }
        if (origins == null || origins.isEmpty()) {
            if (origins == null) {
                origins = new ArrayList<>();
            }
            log.info("load CORS from: default");
            addOrigin(origins, "http://localhost:8180");
        }
        for (String origin : origins) {
            log.info("  allowedOrigin: " + origin);
        }
        config.setAllowedOrigins(origins);
        log.info("==================================================");
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        FilterRegistrationBean<?> bean = new FilterRegistrationBean<CorsFilter>(new CorsFilter(source));
        bean.setOrder(0);
        return bean;
    }

    void addOrigin(List<String> origins, String origin) {
        if (origins.indexOf(origin) == -1) {
            origins.add(origin);
        }
    }

    // ====================================================================================================

    List<String> loadOriginList() {
        List<String> origins = new ArrayList<>();
        String corsJson = appConfigEnvJson;
        File file = new File(corsJson);
        if (file.exists()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(file);
                if (root != null) {
                    JsonNode corsNode = root.get("cors");
                    if (corsNode != null) {
                        JsonNode originNode = corsNode.get("origin");
                        if (originNode != null && originNode.isArray()) {
                            for (JsonNode node : originNode) {
                                String origin = node.asText().trim();
                                if (origin != null && !origin.isEmpty()) {
                                    addOrigin(origins, origin);
                                }
                            }
                        }
                    }
                }
            } catch (IOException e) {
                log.error("CORS JSON 파일 읽기 오류: " + e.getMessage());
            }
        } else {
            log.info("CORS JSON 파일 미존재: " + corsJson);
        }
        return origins;
    }

    // ====================================================================================================
    // ====================================================================================================

}
