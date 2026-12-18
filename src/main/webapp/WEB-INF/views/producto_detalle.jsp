<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="${producto.titulo} - Mercadillo Grupo 3"/>
</jsp:include>

<nav aria-label="Ruta de navegación" class="mb-3">
    <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/productos">Catálogo</a></li>
        <li class="breadcrumb-item active" aria-current="page"><c:out value="${producto.titulo}"/></li>
    </ol>
</nav>

<div class="row g-4">
    <div class="col-md-5">
        <div class="card shadow-sm">
            <img src="${pageContext.request.contextPath}/${producto.imagenPrincipal}"
                 class="card-img-top" style="max-height: 380px; object-fit: contain; background: #eef1f4;"
                 alt="<c:out value='${producto.titulo}'/>">
            <c:if test="${producto.imagenes.size() > 1}">
                <div class="card-body d-flex gap-2 flex-wrap">
                    <c:forEach var="img" items="${producto.imagenes}">
                        <img src="${pageContext.request.contextPath}/${img.rutaImagen}"
                             class="img-thumbnail" style="width: 72px; height: 72px; object-fit: cover;"
                             alt="Foto ${img.orden}">
                    </c:forEach>
                </div>
            </c:if>
        </div>
    </div>

    <div class="col-md-7">
        <div class="card shadow-sm mb-3">
            <div class="card-body">
                <div class="d-flex flex-wrap gap-2 mb-2">
                    <span class="badge bg-secondary"><c:out value="${producto.nombreCategoria}"/></span>
                    <span class="badge bg-info text-dark">Conservación: <c:out value="${producto.conservacion}"/></span>
                    <span class="badge ${producto.estado == 'Disponible' ? 'bg-success' : (producto.estado == 'Reservado' ? 'bg-warning text-dark' : 'bg-dark')}">
                        <c:out value="${producto.estado}"/>
                    </span>
                    <c:if test="${producto.estado == 'Disponible' && producto.stock > 0}">
                        <span class="badge ${producto.stock == 1 ? 'bg-warning text-dark' : 'bg-primary'}">
                            <c:choose>
                                <c:when test="${producto.stock == 1}">Última unidad</c:when>
                                <c:otherwise>${producto.stock} unidades disponibles</c:otherwise>
                            </c:choose>
                        </span>
                    </c:if>
                </div>

                <h1 class="h3 mb-2"><c:out value="${producto.titulo}"/></h1>
                <p class="fs-3 fw-bold text-primary mb-3">
                    <fmt:formatNumber value="${producto.precio}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                </p>
                <p class="mb-3"><c:out value="${producto.descripcion}"/></p>
                <p class="text-muted small mb-3">Publicado el ${producto.fechaFormateada}</p>

                <div class="d-flex flex-wrap gap-2">
                    <c:choose>
                        <c:when test="${not empty sessionScope.usuarioLogueado && sessionScope.usuarioLogueado.idUsuario == producto.idVendedor}">
                            <c:if test="${producto.estado == 'Disponible'}">
                                <a href="${pageContext.request.contextPath}/anuncio/editar?id=${producto.idProducto}"
                                   class="btn btn-outline-primary">
                                    <i class="bi bi-pencil me-1"></i>Editar anuncio
                                </a>
                            </c:if>
                        </c:when>
                        <c:when test="${producto.estado == 'Disponible' && producto.stock > 0}">
                            <form method="post" action="${pageContext.request.contextPath}/carrito" class="d-flex align-items-center gap-2">
                                <input type="hidden" name="accion" value="agregar">
                                <input type="hidden" name="idProducto" value="${producto.idProducto}">
                                <c:if test="${producto.stock > 1}">
                                    <label for="cantidadAgregar" class="visually-hidden">Cantidad</label>
                                    <input type="number" id="cantidadAgregar" name="cantidad" value="1"
                                           min="1" max="${producto.stock}" class="form-control form-control-lg" style="width: 90px;">
                                </c:if>
                                <button type="submit" class="btn btn-primary btn-lg">
                                    <i class="bi bi-cart-plus me-1"></i>Añadir al carrito
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <button type="button" class="btn btn-secondary" disabled>No disponible (${producto.estado})</button>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <c:if test="${not empty producto.libro}">
            <div class="card shadow-sm mb-3">
                <div class="card-header bg-light fw-semibold">
                    <i class="bi bi-journal-bookmark me-1"></i>Ficha bibliográfica del libro
                </div>
                <div class="card-body small">
                    <dl class="row mb-0">
                        <dt class="col-sm-4">Título original</dt>
                        <dd class="col-sm-8"><c:out value="${producto.libro.titulo}"/></dd>
                        <dt class="col-sm-4">Autor(es)</dt>
                        <dd class="col-sm-8"><c:out value="${producto.libro.autoresTexto}"/></dd>
                        <dt class="col-sm-4">Editorial</dt>
                        <dd class="col-sm-8"><c:out value="${producto.libro.nombreEditorial}"/></dd>
                        <dt class="col-sm-4">Materia</dt>
                        <dd class="col-sm-8"><c:out value="${producto.libro.nombreCategoria}"/></dd>
                        <dt class="col-sm-4">ISBN</dt>
                        <dd class="col-sm-8">
                            <c:out value="${not empty producto.libro.isbn ? producto.libro.isbn : 'No especificado'}"/>
                        </dd>
                        <c:if test="${not empty producto.libro.descripcion}">
                            <dt class="col-sm-4">Sinopsis</dt>
                            <dd class="col-sm-8 mb-0"><c:out value="${producto.libro.descripcion}"/></dd>
                        </c:if>
                    </dl>
                </div>
            </div>
        </c:if>

        <div class="card shadow-sm">
            <div class="card-body d-flex align-items-center gap-3">
                <img src="${pageContext.request.contextPath}/${not empty producto.fotoVendedor ? producto.fotoVendedor : 'assets/img/avatar-default.svg'}"
                     alt="Avatar de ${producto.nombreVendedor}" class="rounded-circle" width="52" height="52">
                <div>
                    <div class="fw-semibold">Vendedor: <c:out value="${producto.nombreVendedor}"/></div>
                    <c:if test="${not empty producto.descripcionVendedor}">
                        <div class="text-muted small"><c:out value="${producto.descripcionVendedor}"/></div>
                    </c:if>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
