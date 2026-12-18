# Especificación de Tarea: Fase 2 (Base de Datos, App Compra y Producción)

## 1. Decisiones Cerradas sobre el Modelo E/R (`.drawio` + PDF Análisis)
Al generar el modelo relacional y los scripts SQL a partir del archivo `.drawio` y `Grupo3_AnalisisVerFinal_EntidadRelacionCompraVenta.pdf`, aplica exactamente estas correcciones:
1. **`CV_PRODUCTOS`:** Añadir `descripcion TEXT` y `conservacion VARCHAR(20)` con `CHECK (conservacion IN ('Nuevo', 'Como nuevo', 'Bueno', 'Aceptable'))`.
2. **`CV_IMAGENES_PRODUCTO`:** Crear esta tabla (`id_imagen` PK, `id_producto` FK, `ruta_imagen`, `orden`) exigida en el análisis funcional.
3. **`CV_PROD_LIB`:** Eliminar el campo `estado` sobrante (ya está en `CV_PRODUCTOS`).
4. **`RS_ETIQUETAS`:** Mantenerla tal cual (`id_usuario`, `id_publicacion`), ya que modela menciones a usuarios en publicaciones.
5. **`CV_DETALLE_PEDIDO`:** Mantener `cantidad` con `DEFAULT 1` y `CHECK (cantidad = 1)`.
6. **Reglas de negocio (RN-05 y RN-06):** Validar en la capa de lógica Java que un producto solo esté en un pedido activo y que todos los productos de un pedido pertenezcan al mismo vendedor (no usar triggers SQL).
7. **Buenas prácticas SQL:** Usar `INT UNSIGNED` (o `INT`) con `AUTO_INCREMENT`, `ON DELETE` coherentes, `CHECK` constraints, índices de búsqueda y charset `utf8mb4`.

## 2. Entregables Obligatorios a Generar

### A. Base de Datos MySQL 8.4 (Punto 1 del enunciado)
- Crear `sql/01_schema.sql` (idempotente con `DROP DATABASE IF EXISTS` y creación de usuario dedicado para la app).
- Crear `sql/02_data.sql` con datos de prueba realistas para **todas las tablas** (especialmente usuarios, categorías, libros, autores, editoriales, productos con imágenes y pedidos).
- Ejecutar ambos scripts en el MySQL 8.4 local (`root` / `root1234`) y verificar que todas las tablas y registros se insertan sin errores.

### B. Proyecto Web Maven Jakarta EE (Puntos 2 y 3 del enunciado)
- Generar la estructura estándar Maven (`pom.xml` con `maven-war-plugin`, Java 21, `jakarta.servlet-api`, `jakarta.servlet.jsp.jstl`, `mysql-connector-j`).
- Configurar `src/main/webapp/WEB-INF/web.xml` (versión 6.0 / Jakarta EE 11) para que Eclipse (`C:\Eclipse_Jakarta_EE\workspace`) lo reconozca inmediatamente como *Dynamic Web Project* desplegable en Tomcat 11.
- Compilar el proyecto con `mvn clean package` para verificar que genera el `.war` sin errores.

### C. Módulo Funcional de Compra e Interfaz Web (Punto 3 del enunciado)
Implementar una primera versión funcional con interfaz limpia (**JSP + JSTL + Bootstrap 5 vía CDN**) que cubra el flujo completo de Compra:
1. **Autenticación:** Registro e inicio/cierre de sesión de usuarios (`HttpSession`).
2. **Catálogo y Búsqueda:** Listado de productos disponibles con filtros por palabra clave, categoría, estado de conservación y rango de precio.
3. **Detalle de Producto:** Ficha completa del anuncio, imágenes, datos del vendedor y ficha bibliográfica (ISBN, autor, editorial) si el producto es un libro (`CV_PROD_LIB`).
4. **Publicación de Anuncios:** Formulario para crear/editar un producto en venta (permitiendo vincularlo a un libro).
5. **Proceso de Compra y Pedidos:** Carrito/checkout para generar un pedido (validando RN-05 y RN-06 y actualizando estados), vista de **Mis Pedidos** (comprador), **Pedidos Recibidos** (vendedor) y **Detalle de Pedido**.

### D. Entorno de Producción y Documentación (Punto 5 del enunciado)
- Crear `DEPLOY_PRODUCCION.md` con la guía paso a paso para replicar la BBDD y Apache Tomcat 11 en la máquina virtual de producción (configuración de red, `address="0.0.0.0"` en `server.xml`, apertura de puertos en firewall y despliegue del `.war`).
- Crear `README.md` con instrucciones de importación y arranque en Eclipse + Tomcat 11 local y el paso del modelo E/R al relacional.