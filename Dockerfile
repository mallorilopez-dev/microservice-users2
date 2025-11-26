FROM gradle:8.14-jdk17-alpine AS builder

WORKDIR /app

COPY . .

RUN gradle dependencies
RUN gradle clean bootJar --no-daemon

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /app/build/libs/*.jar app.jar

RUN chown appuser:appgroup /app/app.jar
USER appuser

EXPOSE 8080

ENTRYPOINT [ "sh", "-c", "java -jar app.jar" ]