FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY bank-common/pom.xml bank-common/
COPY bank-gateway/pom.xml bank-gateway/
COPY bank-auth/pom.xml bank-auth/
COPY bank-account/pom.xml bank-account/
RUN mvn dependency:go-offline -B
COPY . .
ARG MODULE=bank-auth
RUN mvn clean package -DskipTests -pl ${MODULE} -am

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG MODULE=bank-auth
COPY --from=builder /app/${MODULE}/target/${MODULE}-1.0.0.jar app.jar
EXPOSE 8081 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
