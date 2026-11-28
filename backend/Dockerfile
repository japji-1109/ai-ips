# Stage 1: Build JAR with Maven & JDK 21
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Debian/Ubuntu glibc-based Java 21 runtime (required by Firestore gRPC/Netty native libs)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/target/ai-ips-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=75.0 -Dserver.port=${PORT:-8080} -jar app.jar"]
