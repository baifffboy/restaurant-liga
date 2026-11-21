FROM bellsoft/liberica-runtime-container:jre-21-glibc
WORKDIR /app
COPY target/kitchen-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]