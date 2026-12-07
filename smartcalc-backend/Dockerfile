# Stage 1: Build the Java web application and package it as a WAR.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Copy dependency manifest first to make Docker layer caching more effective.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Run the WAR in Tomcat. Maven and source code are not copied into
# the runtime image; only the packaged application is included.
FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/target/calculator.war /usr/local/tomcat/webapps/calculator.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
