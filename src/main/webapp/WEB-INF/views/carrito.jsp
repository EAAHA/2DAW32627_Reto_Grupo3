<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="Carrito - Mercadillo Grupo 3"/>
</jsp:include>

<h1 class="h3 mb-3"><i class="bi bi-cart3 me-2"></i>Mi carrito de compra</h1>

<c:choose>
    <c:when test="${empty sessionScope.carrito}">
        <div class="alert alert-info">
            Tu carrito está vacío. <a href="${pageContext.request.contextPath}/productos" class="alert-link">Explorar el catálogo</a>.
        </div>
    </c:when>
    <c:otherwise>
        <div class="alert alert-light border small mb-3">
            <i class="bi bi-info-circle me-1"></i>
            Vendedor del pedido: <strong><c:out value="${sessionScope.carrito[0].producto.nombreVendedor}"/></strong>
            (por regla de negocio RN-06, cada pedido agrupa artículos de un único vendedor).
        </div>

        <div class="table-responsive bg-white rounded shadow-sm mb-3">
            <table class="table align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>Artículo</th>
                    <th>Conservación</th>
                    <th>Precio ud.</th>
                    <th>Cantidad (Stock)</th>
                    <th>Subtotal</th>
                    <th class="text-end">Quitar</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${sessionScope.carrito}">
                    <tr>
                        <td>
                            <a href="${pageContext.request.contextPath}/producto?id=${item.producto.idProducto}" class="fw-semibold text-decoration-none">
                                <c:out value="${item.producto.titulo}"/>
                            </a>
                        </td>
                        <td><c:out value="${item.producto.conservacion}"/></td>
                        <td>
                            <fmt:formatNumber value="${item.producto.precio}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                        </td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/carrito" class="d-flex align-items-center gap-1">
                                <input type="hidden" name="accion" value="actualizar">
                                <input type="hidden" name="idProducto" value="${item.producto.idProducto}">
                                <input type="number" name="cantidad" value="${item.cantidad}"
                                       min="1" max="${item.producto.stock}" class="form-control form-control-sm" style="width: 72px;"
                                       aria-label="Cantidad para ${item.producto.titulo}">
                                <button type="submit" class="btn btn-sm btn-outline-secondary" title="Actualizar cantidad">
                                    <i class="bi bi-arrow-repeat"></i>
                                </button>
                                <span class="text-muted small ms-1">/ ${item.producto.stock}</span>
                            </form>
                        </td>
                        <td class="fw-bold">
                            <fmt:formatNumber value="${item.subtotal}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                        </td>
                        <td class="text-end">
                            <form method="post" action="${pageContext.request.contextPath}/carrito" class="d-inline">
                                <input type="hidden" name="accion" value="quitar">
                                <input type="hidden" name="idProducto" value="${item.producto.idProducto}">
                                <button type="submit" class="btn btn-sm btn-outline-danger" aria-label="Quitar artículo">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
                <tfoot class="table-light">
                <tr>
                    <td colspan="4" class="text-end fw-bold">Total del pedido:</td>
                    <td colspan="2" class="fs-5 fw-bold text-primary">
                        <fmt:formatNumber value="${totalCarrito}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                    </td>
                </tr>
                </tfoot>
            </table>
        </div>

        <div class="d-flex justify-content-between flex-wrap gap-2">
            <form method="post" action="${pageContext.request.contextPath}/carrito">
                <input type="hidden" name="accion" value="vaciar">
                <button type="submit" class="btn btn-outline-secondary">Vaciar carrito</button>
            </form>
            <form method="post" action="${pageContext.request.contextPath}/carrito">
                <input type="hidden" name="accion" value="confirmar">
                <button type="submit" class="btn btn-success btn-lg">
                    <i class="bi bi-check2-circle me-1"></i>Confirmar pedido
                </button>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
