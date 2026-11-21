FROM bellsoft/liberica-runtime-container:jre-21-glibc
WORKDIR /app
COPY target/waiter-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]