FROM maven:3.9.11-eclipse-temurin-17 AS maven
FROM eclipse-temurin:21-jdk

COPY --from=maven /usr/share/maven /usr/share/maven
WORKDIR /app
COPY pom.xml .
COPY src/ src/
RUN /usr/share/maven/bin/mvn --batch-mode verify dependency:copy-dependencies -DincludeScope=runtime

COPY ci/CheckJdbc.java ci/
CMD ["java", "-cp", "target/dependency/*", "ci/CheckJdbc.java"]
