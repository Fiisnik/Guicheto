FROM eclipse-temurin:25.0.5.1_2-jdk-noble AS construction
WORKDIR /construction
COPY .mvn .mvn
COPY mvnw pom.xml lombok.config ./
COPY src src
RUN --mount=type=cache,target=/root/.m2 sh ./mvnw -B -ntp package -Dmaven.test.skip=true
RUN java -Djarmode=tools -jar target/guicheto-*.jar extract --layers --destination extrait

FROM eclipse-temurin:25.0.5.1_2-jre-noble
WORKDIR /application
RUN useradd --system --no-create-home guicheto
COPY --from=construction /construction/extrait/dependencies/ ./
COPY --from=construction /construction/extrait/spring-boot-loader/ ./
COPY --from=construction /construction/extrait/snapshot-dependencies/ ./
COPY --from=construction /construction/extrait/application/ ./
USER guicheto
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java -jar guicheto-*.jar"]
