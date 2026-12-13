FROM maven:3.10.0-eclipse-temurin-27 AS maven
FROM eclipse-temurin:24-jdk

COPY --from=maven /usr/share/maven /usr/share/maven
WORKDIR /app
COPY pom.xml .
COPY src/ src/
RUN /usr/share/maven/bin/mvn --batch-mode verify dependency:copy-dependencies -DincludeScope=runtime

COPY ci/CheckJdbc.java ci/
CMD ["java", "-cp", "target/dependency/*", "ci/CheckJdbc.java"]
