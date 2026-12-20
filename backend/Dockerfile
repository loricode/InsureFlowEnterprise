# «database» es el proyecto de los scripts de SQL: lo entrega docker-compose.yml (additional_contexts)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
COPY --from=database . /database
# Las pruebas ya corrieron antes de construir la imagen (necesitan Docker para Testcontainers)
RUN mvn -B -q package -DskipTests -Ddatabase.dir=/database

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /src/target/insureflow.jar app.jar
USER nobody
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
