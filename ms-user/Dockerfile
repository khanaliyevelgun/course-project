FROM eclipse-temurin:21-jre-alpine
COPY build/libs/ms-user.jar /app/app.jar
WORKDIR /app/
CMD ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]