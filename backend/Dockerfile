# ============================================================
# THE MOUNTAIN Backend Dockerfile (Spring Boot 3 / Java 17)
# 멀티스테이지 빌드: 빌드용 이미지에서 jar를 만들고, 실행용 이미지는 jar만 담아 가볍게 유지
# ============================================================

# ---------- 1단계: 빌드 ----------
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

# 의존성 캐시를 위해 pom.xml만 먼저 복사 후 다운로드
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 소스 복사 후 빌드 (테스트는 스킵 - 더미DB 연결 없이도 빌드되게)
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- 2단계: 실행 ----------
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 빌드 결과 jar만 복사
COPY --from=build /build/target/*.jar app.jar

EXPOSE 8080

# 컨테이너 밖(로컬에 이미 떠있는 MySQL 등)에 접속할 접속정보는
# docker run -e 옵션이나 docker-compose environment로 덮어쓰기 가능
ENV SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/the_mountain?useSSL=false&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
ENV SPRING_DATASOURCE_USERNAME=root
ENV SPRING_DATASOURCE_PASSWORD=root

ENV TZ=Asia/Seoul

ENTRYPOINT ["java", "-jar", "app.jar"]
