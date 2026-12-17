FROM maven:3.9.16-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM tomcat:10.1.63-jdk21-temurin
ENV CATALINA_HOME=/usr/local/tomcat
RUN rm -rf "$CATALINA_HOME/webapps"/*
COPY --from=build /build/target/Exam_Schedule-1.0-SNAPSHOT.war "$CATALINA_HOME/webapps/ROOT.war"
COPY docker-entrypoint.sh /usr/local/bin/exam-scheduler-entrypoint
RUN chmod 755 /usr/local/bin/exam-scheduler-entrypoint
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/exam-scheduler-entrypoint"]
