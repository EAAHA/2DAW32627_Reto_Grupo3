<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="${not empty producto && producto.idProducto > 0 ? 'Editar anuncio' : 'Publicar anuncio'} - Mercadillo Grupo 3"/>
</jsp:include>

<c:set var="esEdicion" value="${not empty producto && producto.idProducto > 0}"/>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="card-header bg-white">
                <h1 class="h4 mb-0">
                    <i class="bi bi-megaphone me-2"></i>
                    ${esEdicion ? 'Editar anuncio' : 'Publicar nuevo anuncio'}
                </h1>
            </div>
            <div class="card-body">
                <form method="post"
                      action="${pageContext.request.contextPath}${esEdicion ? '/anuncio/editar' : '/anuncio/nuevo'}">
                    <c:if test="${esEdicion}">
                        <input type="hidden" name="idProducto" value="${producto.idProducto}">
                    </c:if>

                    <div class="mb-3">
                        <label for="titulo" class="form-label">Título del anuncio *</label>
                        <input type="text" class="form-control" id="titulo" name="titulo" maxlength="150"
                               value="<c:out value='${producto.titulo}'/>" required>
                    </div>

                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="idCategoria" class="form-label">Categoría *</label>
                            <select class="form-select" id="idCategoria" name="idCategoria" required>
                                <option value="">Selecciona...</option>
                                <c:forEach var="cat" items="${categorias}">
                                    <option value="${cat.idCategoria}" ${producto.idCategoria == cat.idCategoria ? 'selected' : ''}>
                                        <c:out value="${cat.nombreCompleto}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-3 mb-3">
                            <label for="conservacion" class="form-label">Conservación *</label>
                            <select class="form-select" id="conservacion" name="conservacion" required>
                                <option value="Nuevo" ${producto.conservacion == 'Nuevo' ? 'selected' : ''}>Nuevo</option>
                                <option value="Como nuevo" ${producto.conservacion == 'Como nuevo' ? 'selected' : ''}>Como nuevo</option>
                                <option value="Bueno" ${producto.conservacion == 'Bueno' || empty producto.conservacion ? 'selected' : ''}>Bueno</option>
                                <option value="Aceptable" ${producto.conservacion == 'Aceptable' ? 'selected' : ''}>Aceptable</option>
                            </select>
                        </div>
                        <div class="col-md-3 mb-3">
                            <label for="precio" class="form-label">Precio (€) *</label>
                            <input type="number" step="0.01" min="0.01" class="form-control" id="precio" name="precio"
                                   value="<c:out value='${producto.precio}'/>" required>
                        </div>
                        <div class="col-md-2 mb-3">
                            <label for="stock" class="form-label">Stock / Uds. *</label>
                            <input type="number" min="1" step="1" class="form-control" id="stock" name="stock"
                                   value="${not empty producto && producto.stock > 0 ? producto.stock : 1}" required>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="descripcion" class="form-label">Descripción *</label>
                        <textarea class="form-control" id="descripcion" name="descripcion" rows="4" required><c:out value="${producto.descripcion}"/></textarea>
                    </div>

                    <div class="mb-3">
                        <label for="idLibro" class="form-label">Vincular a un libro del catálogo (opcional)</label>
                        <select class="form-select" id="idLibro" name="idLibro">
                            <option value="">-- No es un libro / Sin vincular --</option>
                            <c:forEach var="lib" items="${libros}">
                                <option value="${lib.idLibro}" ${idLibroSeleccionado == lib.idLibro ? 'selected' : ''}>
                                    <c:out value="${lib.titulo}"/> (<c:out value="${lib.autoresTexto}"/>)
                                    <c:if test="${not empty lib.isbn}"> - ISBN: ${lib.isbn}</c:if>
                                </option>
                            </c:forEach>
                        </select>
                        <div class="form-text">Si tu libro no aparece en la lista, puedes darlo de alta en el panel lateral.</div>
                    </div>

                    <div class="mb-3">
                        <label for="rutasImagenes" class="form-label">Rutas de imágenes (una por línea, opcional)</label>
                        <textarea class="form-control" id="rutasImagenes" name="rutasImagenes" rows="2"
                                  placeholder="assets/img/libro-dune.svg"><c:out value="${rutasImagenesTexto}"/></textarea>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-save me-1"></i>${esEdicion ? 'Guardar cambios' : 'Publicar anuncio'}
                        </button>
                        <a href="${pageContext.request.contextPath}/mis-anuncios" class="btn btn-outline-secondary">Cancelar</a>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <div class="col-lg-4">
        <div class="card shadow-sm">
            <div class="card-header bg-light fw-semibold">
                <i class="bi bi-book me-1"></i>¿No encuentras el libro? (RF-03)
            </div>
            <div class="card-body">
                <p class="small text-muted">Registra un nuevo título en el catálogo para poder vincularlo a tu anuncio.</p>
                <form method="post" action="${pageContext.request.contextPath}/libro/nuevo">
                    <div class="mb-2">
                        <label for="libroTitulo" class="form-label small">Título del libro *</label>
                        <input type="text" class="form-control form-control-sm" id="libroTitulo" name="libroTitulo" required>
                    </div>
                    <div class="mb-2">
                        <label for="libroIsbn" class="form-label small">ISBN (opcional, único)</label>
                        <input type="text" class="form-control form-control-sm" id="libroIsbn" name="libroIsbn" maxlength="17"
                               placeholder="978-84...">
                    </div>
                    <div class="mb-2">
                        <label for="libroAutores" class="form-label small">Autor(es) separados por coma *</label>
                        <input type="text" class="form-control form-control-sm" id="libroAutores" name="libroAutores"
                               placeholder="Ej: Brandon Sanderson" required>
                    </div>
                    <div class="mb-2">
                        <label for="libroEditorial" class="form-label small">Editorial existente</label>
                        <select class="form-select form-select-sm" id="libroEditorial" name="libroEditorial">
                            <option value="">Selecciona editorial...</option>
                            <c:forEach var="ed" items="${editoriales}">
                                <option value="${ed.idEditorial}"><c:out value="${ed.nombre}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-2">
                        <label for="libroNuevaEditorial" class="form-label small">O nueva editorial</label>
                        <input type="text" class="form-control form-control-sm" id="libroNuevaEditorial" name="libroNuevaEditorial">
                    </div>
                    <div class="mb-2">
                        <label for="libroCategoria" class="form-label small">Materia / Categoría *</label>
                        <select class="form-select form-select-sm" id="libroCategoria" name="libroCategoria" required>
                            <c:forEach var="cat" items="${categorias}">
                                <option value="${cat.idCategoria}"><c:out value="${cat.nombreCompleto}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="libroDescripcion" class="form-label small">Sinopsis breve</label>
                        <textarea class="form-control form-control-sm" id="libroDescripcion" name="libroDescripcion" rows="2"></textarea>
                    </div>
                    <button type="submit" class="btn btn-outline-primary btn-sm w-100">
                        <i class="bi bi-plus-circle me-1"></i>Registrar libro en catálogo
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
