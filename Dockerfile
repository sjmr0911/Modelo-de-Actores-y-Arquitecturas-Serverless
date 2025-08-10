# Imagen base de Java 17 para build
FROM eclipse-temurin:17-jdk AS build

# Crear carpeta de trabajo
WORKDIR /app

# Copiar Maven wrapper, configuración y código fuente
COPY mvnw ./
COPY .mvn/ .mvn/
COPY pom.xml ./
COPY src ./src

# Dar permisos de ejecución al mvnw
RUN chmod +x mvnw

# Descargar dependencias y compilar el proyecto (con empaquetado)
RUN ./mvnw dependency:go-offline
RUN ./mvnw package -DskipTests

# Imagen final para ejecución
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copiar el JAR con dependencias desde la etapa de build
COPY --from=build /app/target/actor-microservice-1.0.0-jar-with-dependencies.jar app.jar

# Exponer puerto 8080
EXPOSE 8080

# Comando para iniciar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
