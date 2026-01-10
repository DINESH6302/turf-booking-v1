# Use Maven for the build stage
FROM maven:3.8-openjdk-11-slim AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Use JRE for the runtime stage
FROM eclipse-temurin:11-jre-jammy
WORKDIR /app
COPY --from=build /app/target/TurfBooking-0.0.1-SNAPSHOT.jar app.jar

# Create tokens directory and copy potential existing tokens
RUN mkdir -p tokens
COPY tokens ./tokens

# Expose the port (Render sets PORT environment variable)
ENV PORT=8080
EXPOSE 8080

# Use shell form to allow variable expansion for PORT
ENTRYPOINT java -Dserver.port=${PORT} -jar app.jar

