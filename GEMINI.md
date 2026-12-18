# Reglas y Contexto del Entorno (Proyecto Grupo 3)

## 1. Stack Tecnológico Estricto (PROHIBIDO usar alternativas)
Cíñete exclusivamente a las tecnologías exigidas por el enunciado:
- **Lenguaje:** Java 21 (`C:\Program Files\Java\jdk-21.0.12.1`)
- **Plataforma Web:** Jakarta EE 11 sobre **Apache Tomcat 11.0.29** (`C:\apache-tomcat-11`).
- **Arquitectura permitida:** Servlets + JSP + JSTL + JDBC puro (o JPA/Hibernate).
- **Gestión y Build:** Apache Maven 3.9.11 (`C:\Users\Ander\.maven\apache-maven-3.9.11`) con empaquetado `war`.
- **Base de Datos:** MySQL Server 8.4.11 (`localhost:3306`), usuario `root`, contraseña `root1234`.
- **Control de versiones:** Git (`init.defaultBranch = main`).
- **IDE y Cliente BBDD:** Eclipse IDE for Enterprise Java (`C:\Eclipse_Jakarta_EE\workspace`, donde ya está registrado Tomcat 11 con JDK 21) y MySQL Workbench.
- **PROHIBICIONES ABSOLUTAS:** No utilizar Spring Boot, servidores embebidos (Jetty/Tomcat embebido), Docker, Gradle, bases de datos en memoria (H2) ni frameworks frontend SPA (React/Angular/Vue).

## 2. Estado Actual del Sistema (Fase 1 Completada)
- Las variables `JAVA_HOME`, `MAVEN_HOME` y el `bin` de MySQL 8.4 ya están configurados en el sistema.
- El servicio de Windows `Tomcat11` está detenido y en modo `Manual` para dejar libre el puerto `8080` a Eclipse.
- El usuario `admin` de Tomcat tiene activo el rol `manager-script`.

## 3. Convenciones de Código y Seguridad
- Todo el código, comentarios, mensajes de interfaz y documentación deben estar en **español**.
- Nunca subir contraseñas reales al repositorio: guardar la conexión a BBDD en un archivo de configuración externo o `.properties` excluido en `.gitignore` (incluyendo un `.properties.example` de plantilla).
