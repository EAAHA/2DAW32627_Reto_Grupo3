# Guía de Despliegue en Producción (Grupo 3)

Este documento detalla los pasos necesarios para replicar la base de datos MySQL 8.4 y desplegar la aplicación web `compraventa-grupo3.war` sobre **Apache Tomcat 11** en la máquina virtual (MV) de producción.

---

## 1. Replicación de la Base de Datos (MySQL 8.4)

1. Copia los scripts `sql/01_schema.sql` y `sql/02_data.sql` a la MV de producción.
2. Ejecuta ambos scripts con un usuario administrador de MySQL (`root`):

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/01_schema.sql
mysql -u root -p --default-character-set=utf8mb4 < sql/02_data.sql
```

3. Verifica que el esquema `grupo3_compraventa` (20 tablas) y el usuario dedicado `app_grupo3` se han creado correctamente:

```bash
mysql -u app_grupo3 -p -D grupo3_compraventa -e "SHOW TABLES;"
```

> **Recomendación de seguridad:** En producción, cambia la contraseña del usuario `app_grupo3` tras ejecutar `01_schema.sql` mediante:
> `ALTER USER 'app_grupo3'@'localhost' IDENTIFIED BY 'TU_PASSWORD_SEGURA';`

---

## 2. Configuración de Red y Apache Tomcat 11

### 2.1. Escucha en todas las interfaces (`server.xml`)
Por defecto, Tomcat puede escuchar únicamente en `localhost` o requerir configuración explícita para aceptar peticiones desde la red local/externa.

1. Edita el archivo `$CATALINA_HOME/conf/server.xml` (en Windows: `C:\apache-tomcat-11\conf\server.xml`).
2. Localiza el conector HTTP en el puerto `8080` y asegúrate de incluir `address="0.0.0.0"` y `URIEncoding="UTF-8"`:

```xml
<Connector port="8080"
           protocol="HTTP/1.1"
           address="0.0.0.0"
           connectionTimeout="20000"
           redirectPort="8443"
           URIEncoding="UTF-8"
           maxParameterCount="1000" />
```

### 2.2. Variables de conexión a la base de datos
La clase `ConexionBD` lee primero las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`, y si no están definidas, recurre a `WEB-INF/classes/db.properties`.

Para no incluir contraseñas de producción en el `.war`, configura las variables de entorno en `$CATALINA_HOME/bin/setenv.bat` (Windows) o `setenv.sh` (Linux):

**Windows (`setenv.bat`):**
```bat
set "DB_URL=jdbc:mysql://localhost:3306/grupo3_compraventa?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid&characterEncoding=UTF-8"
set "DB_USER=app_grupo3"
set "DB_PASSWORD=TU_PASSWORD_SEGURA"
```

**Linux (`setenv.sh`):**
```bash
export DB_URL="jdbc:mysql://localhost:3306/grupo3_compraventa?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid&characterEncoding=UTF-8"
export DB_USER="app_grupo3"
export DB_PASSWORD="TU_PASSWORD_SEGURA"
```

---

## 3. Apertura de Puertos en el Firewall

### En Windows Server / Windows 11 (PowerShell como Administrador):
```powershell
New-NetFirewallRule -DisplayName "Apache Tomcat 11 (8080)" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow
```

### En Linux (UFW - Ubuntu/Debian):
```bash
sudo ufw allow 8080/tcp
sudo ufw reload
```

> Si la base de datos MySQL está en la misma MV que Tomcat, **no** abras el puerto `3306` al exterior.

---

## 4. Despliegue del archivo `.war`

1. Compila el proyecto en tu equipo de desarrollo:
   ```bash
   mvn clean package
   ```
   Se generará `target/compraventa-grupo3.war`.

2. Copia `target/compraventa-grupo3.war` al directorio `webapps/` de Tomcat 11 en la MV de producción (si deseas desplegarlo en la raíz `/`, renómbralo a `ROOT.war`).

3. Inicia (o reinicia) el servicio de Tomcat 11:
   - **Windows:** `net start Tomcat11` (o desde `services.msc`).
   - **Linux:** `sudo systemctl restart tomcat11` o `$CATALINA_HOME/bin/startup.sh`.

4. Verifica el arranque en los logs (`$CATALINA_HOME/logs/catalina.out` o `catalina.<fecha>.log`) y accede desde el navegador a:
   ```text
   http://<IP_MV_PRODUCCION>:8080/compraventa-grupo3/
   ```
