FROM eclipse-temurin:21-jre

# Vincula el paquete de GHCR al repo desde el primer push, para que herede sus permisos de acceso
LABEL org.opencontainers.image.source=https://github.com/Ex-Ignis/GHAS-Lab

WORKDIR /app

# Crea un grupo y un usuario de sistema sin privilegios
RUN groupadd --system appgroup && useradd --system --gid appgroup --uid 10001 appuser

# Copia el JAR compilado desde target/ hacia /app/app.jar
COPY target/*.jar /app/app.jar

EXPOSE 8080

# Cambia la identidad del contenedor a appuser antes de arrancar el proceso
USER appuser

ENTRYPOINT ["java", "-jar", "/app/app.jar"]