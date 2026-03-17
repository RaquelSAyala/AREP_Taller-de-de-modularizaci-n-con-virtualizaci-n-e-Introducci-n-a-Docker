# Laboratorio: Docker con Custom Web Framework

Este proyecto demuestra la migración de una aplicación web previamente construida en Spring Boot hacia un **Framework Web MVC/IoC propio** (Construido en el laboratorio pasado), al cual se le han añadido capacidades de **Concurrencia** y **Apagado Elegante (Graceful Shutdown)**.

El sistema fue empaquetado y contenerizado usando Docker para su ejecución en entornos aislados.

## Requisitos
* Java 17 o superior (El proyecto usa Java 21)
* Maven
* Docker Desktop

## Arquitectura y Diseño
El proyecto ha evolucionado para no depender de Spring Boot, en su lugar, se implementó un Framework Web ligero `WebFramework`.

1. **HttpServer**: Es el motor del servidor. Se encarga de escuchar conexiones en el puerto 4567.
2. **Concurrencia (`ThreadPool`)**: Para que el framework soporte peticiones concurrentes, el `HttpServer` administra un `ExecutorService` (Específicamente un `FixedThreadPool` de 10 hilos). Cada nueva conexión se atiende enviando su socket al ThreadPool como una tarea independiente (`handleRequest()`), previniendo que una petición lenta bloquee las demás.
3. **Apagado Elegante (`Shutdown Hook`)**: Se implementó el método `Runtime.getRuntime().addShutdownHook(...)` dentro del servidor. Al detectar una señal de parada (ej: `Ctrl+C` o `docker stop`), el hook invoca el método `stop()`. Esto cambia la variable de control `running` a false para no recibir más peticiones y espera pacientemente hasta 5 segundos (`awaitTermination`) a que los hilos actuales en el ThreadPool finalicen, antes de cerrar abruptamente.

## Instrucciones de Instalación y Uso Local

1. Compilar y empaquetar el proyecto (Esto copiara las dependencias al directorio target):
```bash
mvn clean install
```
2. Ejecutar la aplicación (Usando las variables del `pom.xml`):
```bash
java -cp "target/classes;target/dependency/*" co.edu.escuelaing.sparkdockerdemolive.RestServiceApplication
```
*(Nota: En sistemas Linux/Mac usar `:` como separador en el classpath en lugar de `;`)*

3. Probar los endpoints:
- `http://localhost:4567/hello?name=Estudiante`
- `http://localhost:4567/pi`

### Evidencia de Peticiones Concurrentes
Se creó un endpoint `/slow-hello?name=Test` que incluye un `Thread.sleep(3000)` para demorar la respuesta 3 segundos. 
Si se abren 3 pestañas o terminales haciendo `curl` a este endpoint al mismo tiempo, las 3 responderán al cabo de los 3 segundos exactos, demostrando que múltiples hilos manejaron las peticiones sin que la segunda esperara a la primera.

### Evidencia de Apagado Elegante
Al detener la aplicación con `Ctrl+C`, en la consola se imprime el mensaje del *Hook*:
`Shutting down gracefully...`
Y el `ThreadPool` espera a que las peticiones se completen antes de cerrar por completo.

## Contenerización con Docker

1. Construir la imagen localmente:
```bash
docker build -t labdocker .
```

2. Ejecutar el contenedor:
```bash
docker run -d -p 4567:4567 --name labdocker-instance labdocker
```

3. Subir a DockerHub (Reemplazar `<usuario>` por el usuario de dockerhub):
```bash
docker tag labdocker <usuario>/labdocker-repo:latest
docker push <usuario>/labdocker-repo:latest
```

## Pruebas y Evidencias de Ejecución

A continuación se presentan las evidencias de las pruebas realizadas para verificar el cumplimiento de los requisitos.

### 1. Ejecución del Framework
Respuesta exitosa de la ruta `/hello` en el puerto `4567`.

![Salida Hello Docker](./Img/HelloDocker.png)

### 2. Múltiples instancias
Ejecución de 3 contenedores independientes corriendo en los puertos 34000, 34001 y 34002.

![Contenedores Corriendo](./Img/ContenedorCorriendo.png)

### 3. Orquestación con Docker Compose
Uso de `docker-compose` para levantar la aplicación junto a un contenedor de MongoDB.

![Docker Compose Up](./Img/DockerCompose.png)

### 4. Docker Hub
Carga exitosa de la imagen al repositorio remoto y visualización de los tags.

![Docker Hub Push](./Img/DockerHubPush.png)
![Docker Repo Tags](./Img/TagsDockerHub.png)

---
*Desarrollado para el laboratorio de AREP - Escuela Colombiana de Ingeniería Julio Garavito.*
