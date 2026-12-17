# Java 최신 LTS(25) + Java4Shell(CVE-2026-114938) 수정 빌드: Temurin 25.0.5.1+2
# 25-jdk-jammy 같은 움직이는 태그 대신 버전 고정 태그 사용 (linux/amd64, linux/arm64 모두 제공)
FROM eclipse-temurin:25.0.5.1_2-jdk-jammy

# ── 사내 이미지 대신 공개 Temurin 이미지에 한국어 로캘·시간대만 맞춤 ──
ENV TZ=Asia/Seoul
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 한국어 로캘: 생성 후 환경변수 지정 (locales 패키지는 베이스 이미지에 포함, 오프라인 빌드 가능)
RUN locale-gen ko_KR.UTF-8
ENV LANG=ko_KR.UTF-8 \
    LANGUAGE=ko_KR:ko \
    LC_ALL=ko_KR.UTF-8

WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080

RUN printf '#!/bin/bash\nexec java ${JAVA_OPTS} -jar -Dspring.profiles.active=cmn,prd /app/app.jar\n' \
      > /app/docker-entrypoint.sh && chmod 755 /app/docker-entrypoint.sh
ENV PATH=/app:$PATH

ENTRYPOINT ["docker-entrypoint.sh"]