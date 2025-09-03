FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Копируем JAR-файл в контейнер
COPY target/tutorial-demo-1-0.0.1-SNAPSHOT.jar app.jar

# Указываем порт (должен совпадать с server.port в application.properties)
EXPOSE 8080

# Запускаем приложение с переменными окружения
ENTRYPOINT ["java", "-jar", "app.jar"]