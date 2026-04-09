FROM eclipse-temurin:21-jdk-alpine AS base
WORKDIR /workspace
RUN apk add --no-cache bash

FROM base AS deps
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

FROM deps AS build
COPY src ./src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM deps AS dev
EXPOSE 8080
CMD ["./mvnw", "-Dspring-boot.run.profiles=dev", "spring-boot:run"]
