-- ============================================================================
-- Proyecto Grupo 3 - Red Social y Módulo de Compra-Venta de Segunda Mano
-- Script 02: Datos de prueba realistas para todas las tablas
-- Contraseña de todos los usuarios de prueba: 123456 (SHA-256)
-- ============================================================================

USE grupo3_compraventa;

-- 1. Usuarios (RS_USUARIOS)
INSERT INTO RS_USUARIOS (nombre_usuario, email, password_hash, descripcion, foto_perfil) VALUES
('laura_lectora', 'laura@grupo3.es', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Apasionada de la novela histórica y la ciencia ficción. Vendo libros cuidados de mi biblioteca.', 'assets/img/avatar-laura.svg'),
('carlos_dev', 'carlos@grupo3.es', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Desarrollador Java y coleccionista de manuales técnicos y cómics.', 'assets/img/avatar-carlos.svg'),
('marta_libros', 'marta@grupo3.es', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Librera aficionada. Envíos rápidos y entregas en mano en Bilbao.', 'assets/img/avatar-marta.svg'),
('diego_fantasia', 'diego@grupo3.es', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Fan de Brandon Sanderson y la fantasía épica.', 'assets/img/avatar-diego.svg');

-- 2. Seguidores (RS_SEGUIDORES)
INSERT INTO RS_SEGUIDORES (id_seguidor, id_seguido) VALUES
(1, 2),
(1, 3),
(2, 1),
(3, 1),
(4, 1),
(4, 3);

-- 3. Publicaciones (RS_PUBLICACIONES)
INSERT INTO RS_PUBLICACIONES (id_usuario, pie_foto, ubicacion) VALUES
(1, 'Ordenando la estantería de otoño. ¡Pronto subiré varios títulos al mercadillo!', 'Bilbao, Vizcaya'),
(2, 'Relectura obligada de Clean Code antes de empezar el nuevo proyecto.', 'Madrid'),
(3, 'Lote recién llegado de novela negra y ciencia ficción clásica.', 'Donostia-San Sebastián');

-- 4. Imágenes de publicaciones (RS_IMAGENES_PUBLICACION)
INSERT INTO RS_IMAGENES_PUBLICACION (id_publicacion, ruta_imagen, orden) VALUES
(1, 'assets/img/libro-dune.svg', 1),
(2, 'assets/img/libro-cleancode.svg', 1),
(3, 'assets/img/libro-fundacion.svg', 1);

-- 5. Comentarios (RS_COMENTARIOS)
INSERT INTO RS_COMENTARIOS (id_usuario, id_publicacion, contenido) VALUES
(2, 1, '¡Avísame si pones a la venta alguno de ciencia ficción!'),
(3, 1, 'Qué buena colección tienes, Laura.'),
(1, 2, 'Un clásico imprescindible para cualquier desarrollador.');

-- 6. Me gusta (RS_ME_GUSTA)
INSERT INTO RS_ME_GUSTA (id_usuario, id_publicacion) VALUES
(2, 1),
(3, 1),
(4, 1),
(1, 2),
(1, 3);

-- 7. Etiquetas / menciones (RS_ETIQUETAS)
INSERT INTO RS_ETIQUETAS (id_usuario, id_publicacion) VALUES
(2, 1),
(1, 3);

-- 8. Chats (RS_CHATS)
INSERT INTO RS_CHATS (tipo_chat) VALUES
('privado'),
('privado');

-- 9. Participantes (RS_PARTICIPANTES)
INSERT INTO RS_PARTICIPANTES (id_chat, id_usuario) VALUES
(1, 1),
(1, 2),
(2, 4),
(2, 3);

-- 10. Mensajes (RS_MENSAJES)
INSERT INTO RS_MENSAJES (id_chat, id_usuario, contenido, fecha_lectura) VALUES
(1, 1, 'Hola Carlos, acabo de reservar tu ejemplar de Clean Code. ¿Podemos quedar el viernes?', NOW()),
(1, 2, '¡Perfecto Laura! El viernes a las 17:00 me viene genial.', NULL),
(2, 4, 'Hola Marta, ¿el libro de El Imperio Final tiene algún subrayado?', NOW()),
(2, 3, 'Hola Diego, está impecable, sin marcas ni dobleces.', NOW());

-- 11. Categorías (CV_CATEGORIAS) - Jerarquía RN-11
INSERT INTO CV_CATEGORIAS (id_categoria_padre, nombre) VALUES
(NULL, 'Libros'),                    -- 1
(NULL, 'Papelería y Accesorios'),    -- 2
(1, 'Ciencia Ficción'),              -- 3
(1, 'Fantasía'),                     -- 4
(1, 'Novela Histórica'),             -- 5
(1, 'Informática y Tecnología'),     -- 6
(1, 'Cómic y Manga'),                -- 7
(1, 'Ensayo y Divulgación');         -- 8

-- 12. Editoriales (CV_EDITORIALES)
INSERT INTO CV_EDITORIALES (nombre) VALUES
('Debolsillo'),          -- 1
('Minotauro'),           -- 2
('Nova'),                -- 3
('Anaya Multimedia'),    -- 4
('Planeta'),             -- 5
('Norma Editorial');     -- 6

-- 13. Autores (CV_AUTORES)
INSERT INTO CV_AUTORES (nombre) VALUES
('Frank Herbert'),       -- 1
('Isaac Asimov'),        -- 2
('Brandon Sanderson'),   -- 3
('Robert C. Martin'),    -- 4
('Carlos Ruiz Zafón'),   -- 5
('Naoki Urasawa'),       -- 6
('Carl Sagan');          -- 7

-- 14. Libros del catálogo (CV_LIBROS)
INSERT INTO CV_LIBROS (titulo, isbn, descripcion, id_editorial, id_categoria) VALUES
('Dune', '978-8497596824', 'Obra maestra de la ciencia ficción ambientada en el planeta desértico Arrakis.', 1, 3),
('Fundación', '978-8497599245', 'Inicio de la legendaria saga galáctica de Hari Seldon y la psicohistoria.', 1, 3),
('El Imperio Final (Nacidos de la Bruma 1)', '978-8466658898', 'Primera entrega de la trilogía Nacidos de la Bruma en un mundo cubierto de ceniza.', 3, 4),
('Clean Code: Código Limpio', '978-8441532106', 'Manual de estilo para el desarrollo ágil de software y buenas prácticas.', 4, 6),
('La Sombra del Viento', '978-8408163381', 'Misterio literario en la Barcelona de posguerra alrededor del Cementerio de los Libros Olvidados.', 5, 5),
('Monster Vol. 1 (Edición Kanzenban)', '978-8467901234', 'Thriller psicológico sobre el Dr. Kenzo Tenma en la Alemania de los años 80.', 6, 7),
('Cosmos', '978-8408053040', 'Clásico de la divulgación científica sobre el universo y nuestro lugar en él.', 5, 8);

-- 15. Relación Libros - Autores (CV_LIBROS_AUTORES)
INSERT INTO CV_LIBROS_AUTORES (id_libro, id_autor, orden) VALUES
(1, 1, 1),
(2, 2, 1),
(3, 3, 1),
(4, 4, 1),
(5, 5, 1),
(6, 6, 1),
(7, 7, 1);

-- 16. Productos / Anuncios en venta (CV_PRODUCTOS)
INSERT INTO CV_PRODUCTOS (id_vendedor, id_categoria, titulo, descripcion, precio, conservacion, stock, estado) VALUES
(1, 3, 'Dune - Edición de bolsillo bien cuidada', 'Leído una sola vez. Sin anotaciones ni páginas dobladas. Edición Debolsillo.', 9.50, 'Como nuevo', 3, 'Disponible'),
(1, 3, 'Fundación (Isaac Asimov)', 'Tapa blanda con ligeras señales de uso en el lomo, interior perfecto.', 7.00, 'Bueno', 2, 'Disponible'),
(3, 4, 'El Imperio Final - Tapa dura Nova', 'Edición ilustrada en tapa dura. Como recién salido de librería.', 16.00, 'Nuevo', 4, 'Disponible'),
(2, 6, 'Clean Code en español (Anaya)', 'Imprescindible para DAW/DAM. Tiene algún subrayado suave a lápiz en el cap. 2.', 22.50, 'Bueno', 1, 'Disponible'),
(3, 5, 'La Sombra del Viento - Carlos Ruiz Zafón', 'Edición conmemorativa en muy buen estado.', 10.00, 'Como nuevo', 0, 'Vendido'),
(2, 7, 'Monster Kanzenban Tomo 1', 'Manga en perfecto estado, guardado en funda protectora.', 11.50, 'Como nuevo', 2, 'Disponible'),
(1, 8, 'Cosmos de Carl Sagan', 'Edición clásica ilustrada, cubierta algo desgastada por los años pero legible al 100%.', 8.00, 'Aceptable', 1, 'Disponible'),
(3, 2, 'Marcapáginas metálico estilo vintage', 'Accesorio de papelería sin estrenar, ideal para regalo lector.', 4.50, 'Nuevo', 5, 'Disponible'),
(4, 4, 'El Camino de los Reyes (Retirado)', 'Anuncio de prueba retirado por el vendedor.', 18.00, 'Bueno', 1, 'Retirado'),
(1, 3, 'Dune - Edición de bolsillo para lectura', 'Segunda copia con cubierta algo marcada por el uso, interior completo y legible.', 6.00, 'Aceptable', 1, 'Disponible');

-- 17. Imágenes de productos (CV_IMAGENES_PRODUCTO)
INSERT INTO CV_IMAGENES_PRODUCTO (id_producto, ruta_imagen, orden) VALUES
(1, 'assets/img/libro-dune.svg', 1),
(2, 'assets/img/libro-fundacion.svg', 1),
(3, 'assets/img/libro-mistborn.svg', 1),
(4, 'assets/img/libro-cleancode.svg', 1),
(5, 'assets/img/libro-sombra.svg', 1),
(6, 'assets/img/libro-monster.svg', 1),
(7, 'assets/img/libro-cosmos.svg', 1),
(8, 'assets/img/accesorio-marcapaginas.svg', 1),
(9, 'assets/img/libro-mistborn.svg', 1),
(10, 'assets/img/libro-dune.svg', 1);

-- 18. Relación Producto - Libro (CV_PROD_LIB)
INSERT INTO CV_PROD_LIB (id_producto, id_libro) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6),
(7, 7),
(10, 1);

-- 19. Pedidos (CV_PEDIDOS)
-- Pedido 1: Laura compra Clean Code a Carlos (Pendiente -> producto 4 en estado Reservado)
-- Pedido 2: Diego compra La Sombra del Viento a Marta (Entregado -> producto 5 en estado Vendido)
INSERT INTO CV_PEDIDOS (id_comprador, total, estado) VALUES
(1, 22.50, 'Pendiente'),
(4, 10.00, 'Entregado');

-- 20. Detalle de pedidos (CV_DETALLE_PEDIDO)
INSERT INTO CV_DETALLE_PEDIDO (id_pedido, id_producto, precio_unitario, cantidad) VALUES
(1, 4, 22.50, 1),
(2, 5, 10.00, 1);
