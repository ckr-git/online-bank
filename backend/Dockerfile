FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY bank-common/pom.xml bank-common/
COPY bank-gateway/pom.xml bank-gateway/
COPY bank-auth/pom.xml bank-auth/
COPY bank-account/pom.xml bank-account/
COPY bank-workflow/pom.xml bank-workflow/
COPY bank-notification/pom.xml bank-notification/
COPY bank-risk/pom.xml bank-risk/
COPY bank-ledger/pom.xml bank-ledger/
COPY bank-reporting/pom.xml bank-reporting/
RUN mvn dependency:go-offline -B || true
COPY . .
ARG MODULE=bank-auth
RUN mvn clean package -DskipTests -pl ${MODULE} -am

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG MODULE=bank-auth
COPY --from=builder /app/${MODULE}/target/${MODULE}-1.0.0.jar app.jar
EXPOSE 8081 8082 8083 8084 8085 8086 8087 8088
ENTRYPOINT ["java", "-jar", "app.jar"]
