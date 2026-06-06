# 1단계: 빌드 (Gradle + JDK 17로 jar 생성)
FROM gradle:8.14.3-jdk17 AS build
WORKDIR /app
COPY . .
RUN gradle bootJar --no-daemon

# 2단계: 실행 (가벼운 JRE 이미지에 jar만 복사)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
