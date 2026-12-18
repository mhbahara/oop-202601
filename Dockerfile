# Tahap 1: build modul core + api dengan JDK 21.
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY core/pom.xml core/pom.xml
COPY api/pom.xml api/pom.xml
COPY core/src core/src
COPY api/src api/src
RUN mvn -B -ntp -pl api -am package -DskipTests

# Tahap 2: image akhir hanya berisi JRE dan jar aplikasi.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/api/target/asetpinjam-api-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
