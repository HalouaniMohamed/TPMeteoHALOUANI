FROM maven:3.10.2-eclipse-temurin-27 AS build
WORKDIR /src
# The libraries change less often than the code: in their own layer, they are downloaded only when pom.xml changes.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package
# Split the jar: the libraries (large, stable) go apart from our classes (small, often changed).
RUN java -Djarmode=tools -jar target/app.jar extract --layers --destination layers

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /src/layers/dependencies/ ./
COPY --from=build /src/layers/spring-boot-loader/ ./
COPY --from=build /src/layers/snapshot-dependencies/ ./
COPY --from=build /src/layers/application/ ./
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
