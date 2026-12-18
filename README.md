# Mercadillo Grupo 3 — Módulo de Compra-Venta de Segunda Mano

Aplicación web desarrollada en **Java 21 + Jakarta EE 11 (Servlets + JSP + JSTL + JDBC puro)** sobre **Apache Tomcat 11** y **MySQL 8.4**, siguiendo las especificaciones funcionales y el modelo E/R del Proyecto Grupo 3.

---

## 1. Stack Tecnológico

- **Lenguaje:** Java 21
- **Plataforma Web:** Jakarta EE 11 (Servlet 6.0, JSP, JSTL 3.0)
- **Servidor de Aplicaciones:** Apache Tomcat 11.0.29
- **Build y Dependencias:** Apache Maven 3.9.11 (`packaging: war`)
- **Base de Datos:** MySQL Server 8.4.11 (`utf8mb4`)
- **Interfaz:** Bootstrap 5 (CDN) + Bootstrap Icons

---

## 2. Paso del Modelo E/R al Modelo Relacional (`modelo_er_v4.drawio`)

A partir del diagrama [`modelo_er_v4.drawio`](modelo_er_v4.drawio) (y su exportación [`modelo_er_v4.drawio.pdf`](modelo_er_v4.drawio.pdf)) junto al documento funcional `Grupo3_AnalisisVerFinal_EntidadRelacionCompraVenta.pdf`, se ha generado el esquema relacional en [`sql/01_schema.sql`](sql/01_schema.sql) aplicando las siguientes decisiones de diseño y reglas de negocio:

1. **`CV_PRODUCTOS`:** Incorpora `descripcion TEXT`, `conservacion VARCHAR(20)` (`CHECK (conservacion IN ('Nuevo', 'Como nuevo', 'Bueno', 'Aceptable'))`), `stock INT UNSIGNED NOT NULL DEFAULT 1` (`CHECK (stock >= 0)`), `CHECK (precio > 0)` (RN-04) y `CHECK (estado IN ('Disponible', 'Reservado', 'Vendido', 'Retirado'))`.
2. **`CV_IMAGENES_PRODUCTO`:** Tabla dedicada para las fotografías de cada anuncio (`id_imagen`, `id_producto` FK con `ON DELETE CASCADE`, `ruta_imagen`, `orden`).
3. **`CV_PROD_LIB`:** Relación 1:1 opcional entre un anuncio (`CV_PRODUCTOS`) y un libro del catálogo (`CV_LIBROS`), sin columna `estado` redundante.
4. **`RS_ETIQUETAS`:** Mantiene la clave primaria compuesta `(id_usuario, id_publicacion)` para modelar menciones en publicaciones.
5. **`CV_DETALLE_PEDIDO`:** Permite múltiples unidades por línea mediante `cantidad INT UNSIGNED NOT NULL DEFAULT 1` y `CHECK (cantidad >= 1)`.
6. **Reglas de negocio en capa Java (`ProductoDAO` y `PedidoDAO`):**
   - **RN-03 (Agrupación por stock al publicar):** Si un vendedor publica un artículo que ya tiene activo (`Disponible`) con el mismo libro (o mismo título y categoría), misma conservación y mismo precio, no se duplica la fila en `CV_PRODUCTOS`, sino que se incrementa su `stock`. Si varía la conservación o el precio, se crea un anuncio independiente.
   - **RN-05 (Control transaccional de stock):** Al confirmar un pedido se bloquean las filas con `SELECT ... FOR UPDATE`, se valida `1 <= cantidad <= stock`, se descuenta `stock = stock - cantidad` y solo se cambia `estado = 'Vendido'` cuando `stock` llega a `0`. Al cancelar un pedido, se devuelve `stock = stock + cantidad` y se restaura `estado = 'Disponible'`.
   - **RN-06 (Vendedor único por pedido):** Todos los productos de un mismo pedido pertenecen al mismo vendedor.
7. **Buenas prácticas SQL:** Claves primarias `INT UNSIGNED AUTO_INCREMENT`, charset `utf8mb4`, integridad referencial coherente (`CASCADE`/`RESTRICT`/`SET NULL`) e índices de búsqueda en productos, libros, autores y pedidos.

---

## 3. Instalación y Puesta en Marcha Local

### 3.1. Base de datos MySQL 8.4
Ejecuta los scripts SQL incluidos en la carpeta `sql/`:

```powershell
Get-Content sql\01_schema.sql -Raw -Encoding UTF8 | mysql -u root -proot1234 --default-character-set=utf8mb4
Get-Content sql\02_data.sql -Raw -Encoding UTF8 | mysql -u root -proot1234 --default-character-set=utf8mb4
```

### 3.2. Archivo de credenciales (`db.properties`)
Por seguridad, `src/main/resources/db.properties` está excluido en `.gitignore`. Antes de compilar o arrancar, copia la plantilla:

```powershell
Copy-Item src\main\resources\db.properties.example src\main\resources\db.properties
```
Y ajusta `db.user` y `db.password` si es necesario (por defecto `app_grupo3` / `Grupo3_App_2026!`).

### 3.3. Importación y arranque en Eclipse + Tomcat 11
1. Abre **Eclipse IDE for Enterprise Java** (`C:\Eclipse_Jakarta_EE\workspace`).
2. Ve a **File > Import > Maven > Existing Maven Projects**.
3. Selecciona la carpeta raíz del proyecto y pulsa **Finish**.
4. Haz clic derecho sobre el proyecto > **Maven > Update Project...** (`Alt + F5`) para sincronizar la faceta *Dynamic Web Module 6.0*.
5. Asegúrate de que el servicio de Windows `Tomcat11` esté detenido (para dejar libre el puerto `8080`).
6. En la vista **Servers** de Eclipse, haz clic derecho sobre **Apache Tomcat v11.0** > **Add and Remove...**, añade `compraventa-grupo3` y pulsa **Start**.

### 3.4. Compilación por línea de comandos
```powershell
mvn clean package
```
Genera el artefacto desplegable en `target/compraventa-grupo3.war`.

---

## 4. Acceso y Usuarios de Prueba

Una vez desplegado en Tomcat 11, accede a:
- **URL principal:** `http://localhost:8080/compraventa-grupo3/`

**Usuarios precargados** (contraseña para todos: `123456`):
- `laura_lectora` (`laura@grupo3.es`)
- `carlos_dev` (`carlos@grupo3.es`)
- `marta_libros` (`marta@grupo3.es`)
- `diego_fantasia` (`diego@grupo3.es`)

---

## 5. Despliegue en Producción

Consulta la guía completa en [`DEPLOY_PRODUCCION.md`](DEPLOY_PRODUCCION.md).
