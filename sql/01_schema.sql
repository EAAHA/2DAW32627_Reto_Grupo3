-- ============================================================================
-- Proyecto Grupo 3 - Red Social y Módulo de Compra-Venta de Segunda Mano
-- Script 01: Creación de base de datos, usuario de aplicación y esquema
-- Motor: MySQL 8.4 (utf8mb4)
-- ============================================================================

DROP DATABASE IF EXISTS grupo3_compraventa;
CREATE DATABASE grupo3_compraventa
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE grupo3_compraventa;

-- Usuario dedicado para la aplicación web (principio de mínimo privilegio)
CREATE USER IF NOT EXISTS 'app_grupo3'@'localhost' IDENTIFIED BY 'Grupo3_App_2026!';
CREATE USER IF NOT EXISTS 'app_grupo3'@'%' IDENTIFIED BY 'Grupo3_App_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON grupo3_compraventa.* TO 'app_grupo3'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON grupo3_compraventa.* TO 'app_grupo3'@'%';
FLUSH PRIVILEGES;

-- ============================================================================
-- MÓDULO RED SOCIAL (RS_*)
-- ============================================================================

CREATE TABLE RS_USUARIOS (
    id_usuario INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    descripcion VARCHAR(300) NULL,
    foto_perfil VARCHAR(255) NULL,
    CONSTRAINT uq_usuarios_nombre UNIQUE (nombre_usuario),
    CONSTRAINT uq_usuarios_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_SEGUIDORES (
    id_seguidor INT UNSIGNED NOT NULL,
    id_seguido INT UNSIGNED NOT NULL,
    fecha_seguimiento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_seguidor, id_seguido),
    CONSTRAINT fk_seguidores_seguidor FOREIGN KEY (id_seguidor)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_seguidores_seguido FOREIGN KEY (id_seguido)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE,
    CONSTRAINT chk_seguidores_distintos CHECK (id_seguidor <> id_seguido)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_PUBLICACIONES (
    id_publicacion INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT UNSIGNED NOT NULL,
    pie_foto VARCHAR(500) NULL,
    ubicacion VARCHAR(300) NULL,
    fecha_publicacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_publicaciones_usuario FOREIGN KEY (id_usuario)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_IMAGENES_PUBLICACION (
    id_imagen INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_publicacion INT UNSIGNED NOT NULL,
    ruta_imagen VARCHAR(255) NOT NULL,
    orden INT UNSIGNED NOT NULL DEFAULT 1,
    CONSTRAINT fk_img_pub_publicacion FOREIGN KEY (id_publicacion)
        REFERENCES RS_PUBLICACIONES (id_publicacion) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_COMENTARIOS (
    id_comentario INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT UNSIGNED NOT NULL,
    id_publicacion INT UNSIGNED NOT NULL,
    contenido VARCHAR(500) NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comentarios_usuario FOREIGN KEY (id_usuario)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_comentarios_publicacion FOREIGN KEY (id_publicacion)
        REFERENCES RS_PUBLICACIONES (id_publicacion) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_ME_GUSTA (
    id_usuario INT UNSIGNED NOT NULL,
    id_publicacion INT UNSIGNED NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_usuario, id_publicacion),
    CONSTRAINT fk_megusta_usuario FOREIGN KEY (id_usuario)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_megusta_publicacion FOREIGN KEY (id_publicacion)
        REFERENCES RS_PUBLICACIONES (id_publicacion) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_ETIQUETAS (
    id_usuario INT UNSIGNED NOT NULL,
    id_publicacion INT UNSIGNED NOT NULL,
    PRIMARY KEY (id_usuario, id_publicacion),
    CONSTRAINT fk_etiquetas_usuario FOREIGN KEY (id_usuario)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_etiquetas_publicacion FOREIGN KEY (id_publicacion)
        REFERENCES RS_PUBLICACIONES (id_publicacion) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_CHATS (
    id_chat INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    tipo_chat VARCHAR(20) NOT NULL DEFAULT 'privado',
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_PARTICIPANTES (
    id_chat INT UNSIGNED NOT NULL,
    id_usuario INT UNSIGNED NOT NULL,
    fecha_union DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_chat, id_usuario),
    CONSTRAINT fk_participantes_chat FOREIGN KEY (id_chat)
        REFERENCES RS_CHATS (id_chat) ON DELETE CASCADE,
    CONSTRAINT fk_participantes_usuario FOREIGN KEY (id_usuario)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RS_MENSAJES (
    id_mensaje INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_chat INT UNSIGNED NOT NULL,
    id_usuario INT UNSIGNED NOT NULL,
    contenido TEXT NOT NULL,
    fecha_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_lectura DATETIME NULL,
    CONSTRAINT fk_mensajes_chat FOREIGN KEY (id_chat)
        REFERENCES RS_CHATS (id_chat) ON DELETE CASCADE,
    CONSTRAINT fk_mensajes_usuario FOREIGN KEY (id_usuario)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- MÓDULO COMPRA-VENTA (CV_*)
-- ============================================================================

CREATE TABLE CV_CATEGORIAS (
    id_categoria INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_categoria_padre INT UNSIGNED NULL,
    nombre VARCHAR(100) NOT NULL,
    CONSTRAINT fk_categorias_padre FOREIGN KEY (id_categoria_padre)
        REFERENCES CV_CATEGORIAS (id_categoria) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_EDITORIALES (
    id_editorial INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    CONSTRAINT uq_editoriales_nombre UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_AUTORES (
    id_autor INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_LIBROS (
    id_libro INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    isbn VARCHAR(17) NULL,
    descripcion TEXT NULL,
    id_editorial INT UNSIGNED NOT NULL,
    id_categoria INT UNSIGNED NOT NULL,
    CONSTRAINT uq_libros_isbn UNIQUE (isbn),
    CONSTRAINT fk_libros_editorial FOREIGN KEY (id_editorial)
        REFERENCES CV_EDITORIALES (id_editorial) ON DELETE RESTRICT,
    CONSTRAINT fk_libros_categoria FOREIGN KEY (id_categoria)
        REFERENCES CV_CATEGORIAS (id_categoria) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_LIBROS_AUTORES (
    id_libro INT UNSIGNED NOT NULL,
    id_autor INT UNSIGNED NOT NULL,
    orden TINYINT UNSIGNED NOT NULL DEFAULT 1,
    PRIMARY KEY (id_libro, id_autor),
    CONSTRAINT fk_lib_aut_libro FOREIGN KEY (id_libro)
        REFERENCES CV_LIBROS (id_libro) ON DELETE CASCADE,
    CONSTRAINT fk_lib_aut_autor FOREIGN KEY (id_autor)
        REFERENCES CV_AUTORES (id_autor) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_PRODUCTOS (
    id_producto INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_vendedor INT UNSIGNED NOT NULL,
    id_categoria INT UNSIGNED NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    precio DECIMAL(8,2) NOT NULL,
    conservacion VARCHAR(20) NOT NULL,
    stock INT UNSIGNED NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Disponible',
    fecha_publicacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_productos_precio CHECK (precio > 0),
    CONSTRAINT chk_productos_conservacion CHECK (conservacion IN ('Nuevo', 'Como nuevo', 'Bueno', 'Aceptable')),
    CONSTRAINT chk_productos_stock CHECK (stock >= 0),
    CONSTRAINT chk_productos_estado CHECK (estado IN ('Disponible', 'Reservado', 'Vendido', 'Retirado')),
    CONSTRAINT fk_productos_vendedor FOREIGN KEY (id_vendedor)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE RESTRICT,
    CONSTRAINT fk_productos_categoria FOREIGN KEY (id_categoria)
        REFERENCES CV_CATEGORIAS (id_categoria) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_IMAGENES_PRODUCTO (
    id_imagen INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_producto INT UNSIGNED NOT NULL,
    ruta_imagen VARCHAR(255) NOT NULL,
    orden INT UNSIGNED NOT NULL DEFAULT 1,
    CONSTRAINT fk_img_prod_producto FOREIGN KEY (id_producto)
        REFERENCES CV_PRODUCTOS (id_producto) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_PROD_LIB (
    id_prod_lib INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_producto INT UNSIGNED NOT NULL,
    id_libro INT UNSIGNED NOT NULL,
    CONSTRAINT uq_prod_lib_producto UNIQUE (id_producto),
    CONSTRAINT fk_prod_lib_producto FOREIGN KEY (id_producto)
        REFERENCES CV_PRODUCTOS (id_producto) ON DELETE CASCADE,
    CONSTRAINT fk_prod_lib_libro FOREIGN KEY (id_libro)
        REFERENCES CV_LIBROS (id_libro) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_PEDIDOS (
    id_pedido INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_comprador INT UNSIGNED NOT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(8,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    CONSTRAINT chk_pedidos_total CHECK (total > 0),
    CONSTRAINT chk_pedidos_estado CHECK (estado IN ('Pendiente', 'Aceptado', 'Entregado', 'Cancelado')),
    CONSTRAINT fk_pedidos_comprador FOREIGN KEY (id_comprador)
        REFERENCES RS_USUARIOS (id_usuario) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE CV_DETALLE_PEDIDO (
    id_detalle INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT UNSIGNED NOT NULL,
    id_producto INT UNSIGNED NOT NULL,
    precio_unitario DECIMAL(8,2) NOT NULL,
    cantidad INT UNSIGNED NOT NULL DEFAULT 1,
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario > 0),
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad >= 1),
    CONSTRAINT uq_detalle_pedido_producto UNIQUE (id_pedido, id_producto),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido)
        REFERENCES CV_PEDIDOS (id_pedido) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
        REFERENCES CV_PRODUCTOS (id_producto) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- ÍNDICES DE BÚSQUEDA Y RENDIMIENTO
-- ============================================================================

CREATE INDEX idx_productos_estado_fecha ON CV_PRODUCTOS (estado, fecha_publicacion DESC);
CREATE INDEX idx_productos_categoria ON CV_PRODUCTOS (id_categoria);
CREATE INDEX idx_productos_vendedor ON CV_PRODUCTOS (id_vendedor);
CREATE INDEX idx_productos_precio ON CV_PRODUCTOS (precio);
CREATE INDEX idx_libros_titulo ON CV_LIBROS (titulo);
CREATE INDEX idx_autores_nombre ON CV_AUTORES (nombre);
CREATE INDEX idx_pedidos_comprador ON CV_PEDIDOS (id_comprador, fecha_pedido DESC);
CREATE INDEX idx_detalle_producto ON CV_DETALLE_PEDIDO (id_producto);
