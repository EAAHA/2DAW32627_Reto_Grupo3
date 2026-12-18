<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="Mis anuncios - Mercadillo Grupo 3"/>
</jsp:include>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0">Mis anuncios publicados</h1>
    <a href="${pageContext.request.contextPath}/anuncio/nuevo" class="btn btn-success">
        <i class="bi bi-plus-lg me-1"></i>Nuevo anuncio
    </a>
</div>

<c:choose>
    <c:when test="${empty anuncios}">
        <div class="alert alert-info">Todavía no has publicado ningún anuncio.</div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive bg-white rounded shadow-sm">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>Artículo</th>
                    <th>Categoría</th>
                    <th>Conservación</th>
                    <th>Precio</th>
                    <th>Stock</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="a" items="${anuncios}">
                    <tr>
                        <td>
                            <a href="${pageContext.request.contextPath}/producto?id=${a.idProducto}" class="fw-semibold text-decoration-none">
                                <c:out value="${a.titulo}"/>
                            </a>
                            <div class="small text-muted">${a.fechaFormateada}</div>
                        </td>
                        <td><c:out value="${a.nombreCategoria}"/></td>
                        <td><c:out value="${a.conservacion}"/></td>
                        <td class="fw-bold">
                            <fmt:formatNumber value="${a.precio}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                        </td>
                        <td>${a.stock} ud(s).</td>
                        <td>
                            <span class="badge ${a.estado == 'Disponible' ? 'bg-success' : (a.estado == 'Reservado' ? 'bg-warning text-dark' : (a.estado == 'Vendido' ? 'bg-primary' : 'bg-secondary'))}">
                                <c:out value="${a.estado}"/>
                            </span>
                        </td>
                        <td class="text-end">
                            <c:if test="${a.estado == 'Disponible'}">
                                <a href="${pageContext.request.contextPath}/anuncio/editar?id=${a.idProducto}"
                                   class="btn btn-sm btn-outline-primary me-1">
                                    <i class="bi bi-pencil"></i> Editar
                                </a>
                                <form method="post" action="${pageContext.request.contextPath}/anuncio/retirar" class="d-inline"
                                      onsubmit="return confirm('¿Seguro que deseas retirar este anuncio?');">
                                    <input type="hidden" name="idProducto" value="${a.idProducto}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">
                                        <i class="bi bi-x-circle"></i> Retirar
                                    </button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
