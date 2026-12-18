<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="Catálogo - Mercadillo Grupo 3"/>
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <div>
        <h1 class="h3 mb-0">Artículos en venta</h1>
        <p class="text-muted small mb-0">${totalResultados} resultado(s) disponible(s)</p>
    </div>
    <c:if test="${not empty sessionScope.usuarioLogueado}">
        <a href="${pageContext.request.contextPath}/anuncio/nuevo" class="btn btn-success">
            <i class="bi bi-plus-lg me-1"></i>Publicar anuncio
        </a>
    </c:if>
</div>

<div class="card shadow-sm mb-4">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/productos" class="row g-2 align-items-end">
            <div class="col-md-3">
                <label for="q" class="form-label small fw-semibold">Buscar</label>
                <input type="text" class="form-control form-control-sm" id="q" name="q"
                       placeholder="Título, autor, editorial o ISBN..." value="<c:out value='${q}'/>">
            </div>
            <div class="col-md-2">
                <label for="categoria" class="form-label small fw-semibold">Categoría</label>
                <select class="form-select form-select-sm" id="categoria" name="categoria">
                    <option value="">Todas</option>
                    <c:forEach var="cat" items="${categorias}">
                        <option value="${cat.idCategoria}" ${categoriaSeleccionada == cat.idCategoria ? 'selected' : ''}>
                            <c:out value="${cat.nombreCompleto}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <label for="conservacion" class="form-label small fw-semibold">Conservación</label>
                <select class="form-select form-select-sm" id="conservacion" name="conservacion">
                    <option value="">Cualquiera</option>
                    <option value="Nuevo" ${conservacionSeleccionada == 'Nuevo' ? 'selected' : ''}>Nuevo</option>
                    <option value="Como nuevo" ${conservacionSeleccionada == 'Como nuevo' ? 'selected' : ''}>Como nuevo</option>
                    <option value="Bueno" ${conservacionSeleccionada == 'Bueno' ? 'selected' : ''}>Bueno</option>
                    <option value="Aceptable" ${conservacionSeleccionada == 'Aceptable' ? 'selected' : ''}>Aceptable</option>
                </select>
            </div>
            <div class="col-md-1">
                <label for="precioMin" class="form-label small fw-semibold">Mín. (€)</label>
                <input type="number" step="0.01" min="0" class="form-control form-control-sm" id="precioMin" name="precioMin"
                       value="<c:out value='${precioMin}'/>">
            </div>
            <div class="col-md-1">
                <label for="precioMax" class="form-label small fw-semibold">Máx. (€)</label>
                <input type="number" step="0.01" min="0" class="form-control form-control-sm" id="precioMax" name="precioMax"
                       value="<c:out value='${precioMax}'/>">
            </div>
            <div class="col-md-2">
                <label for="orden" class="form-label small fw-semibold">Ordenar</label>
                <select class="form-select form-select-sm" id="orden" name="orden">
                    <option value="fecha_desc" ${ordenSeleccionado == 'fecha_desc' || empty ordenSeleccionado ? 'selected' : ''}>Más recientes</option>
                    <option value="fecha_asc" ${ordenSeleccionado == 'fecha_asc' ? 'selected' : ''}>Más antiguos</option>
                    <option value="precio_asc" ${ordenSeleccionado == 'precio_asc' ? 'selected' : ''}>Precio: menor a mayor</option>
                    <option value="precio_desc" ${ordenSeleccionado == 'precio_desc' ? 'selected' : ''}>Precio: mayor a menor</option>
                </select>
            </div>
            <div class="col-md-1 d-grid">
                <button type="submit" class="btn btn-primary btn-sm">Filtrar</button>
            </div>
        </form>
    </div>
</div>

<c:choose>
    <c:when test="${empty productos}">
        <div class="alert alert-info">
            <i class="bi bi-info-circle me-2"></i>No se han encontrado artículos disponibles con los filtros actuales.
            <a href="${pageContext.request.contextPath}/productos" class="alert-link ms-1">Ver todos</a>.
        </div>
    </c:when>
    <c:otherwise>
        <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
            <c:forEach var="p" items="${productos}">
                <div class="col">
                    <div class="card h-100 shadow-sm card-producto">
                        <img src="${pageContext.request.contextPath}/${p.imagenPrincipal}"
                             class="card-img-top img-portada" alt="<c:out value='${p.titulo}'/>">
                        <div class="card-body d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-start mb-1 flex-wrap gap-1">
                                <span class="badge bg-secondary"><c:out value="${p.nombreCategoria}"/></span>
                                <span class="badge bg-info text-dark"><c:out value="${p.conservacion}"/></span>
                                <span class="badge ${p.stock == 1 ? 'bg-warning text-dark' : 'bg-success'}">
                                    <c:choose>
                                        <c:when test="${p.stock == 1}">Última unidad</c:when>
                                        <c:otherwise>${p.stock} unidades disponibles</c:otherwise>
                                    </c:choose>
                                </span>
                            </div>
                            <h2 class="h5 card-title mt-2">
                                <a href="${pageContext.request.contextPath}/producto?id=${p.idProducto}"
                                   class="text-decoration-none text-dark stretched-link">
                                    <c:out value="${p.titulo}"/>
                                </a>
                            </h2>
                            <p class="card-text text-muted small flex-grow-1">
                                <c:out value="${p.descripcion.length() > 95 ? p.descripcion.substring(0, 95).concat('...') : p.descripcion}"/>
                            </p>
                            <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                                <span class="fs-5 fw-bold text-primary">
                                    <fmt:formatNumber value="${p.precio}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                                </span>
                                <small class="text-muted">
                                    <i class="bi bi-person me-1"></i><c:out value="${p.nombreVendedor}"/>
                                </small>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>

        <c:if test="${totalPaginas > 1}">
            <nav aria-label="Paginación de resultados" class="mt-4">
                <ul class="pagination justify-content-center">
                    <c:forEach var="i" begin="1" end="${totalPaginas}">
                        <li class="page-item ${i == paginaActual ? 'active' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/productos?pagina=${i}&amp;q=${q}&amp;categoria=${categoriaSeleccionada}&amp;conservacion=${conservacionSeleccionada}&amp;precioMin=${precioMin}&amp;precioMax=${precioMax}&amp;orden=${ordenSeleccionado}">
                                ${i}
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </nav>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
