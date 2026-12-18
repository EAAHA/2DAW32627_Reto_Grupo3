<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="${modo == 'vendedor' ? 'Pedidos recibidos' : 'Mis pedidos'} - Mercadillo Grupo 3"/>
</jsp:include>

<h1 class="h3 mb-3">
    <c:choose>
        <c:when test="${modo == 'vendedor'}">
            <i class="bi bi-inbox me-2"></i>Pedidos recibidos (Ventas)
        </c:when>
        <c:otherwise>
            <i class="bi bi-bag-check me-2"></i>Mis pedidos (Compras)
        </c:otherwise>
    </c:choose>
</h1>

<c:choose>
    <c:when test="${empty pedidos}">
        <div class="alert alert-info">No hay pedidos registrados en esta sección.</div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive bg-white rounded shadow-sm">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>Pedido</th>
                    <th>Fecha</th>
                    <th>${modo == 'vendedor' ? 'Comprador' : 'Vendedor'}</th>
                    <th>Artículos</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th class="text-end">Detalle</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="ped" items="${pedidos}">
                    <tr>
                        <td class="fw-bold">#${ped.idPedido}</td>
                        <td>${ped.fechaFormateada}</td>
                        <td>
                            <c:out value="${modo == 'vendedor' ? ped.nombreComprador : ped.nombreVendedor}"/>
                        </td>
                        <td>${ped.detalles.size()} artículo(s)</td>
                        <td class="fw-bold">
                            <fmt:formatNumber value="${ped.total}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                        </td>
                        <td>
                            <span class="badge ${ped.estado == 'Pendiente' ? 'bg-warning text-dark' : (ped.estado == 'Aceptado' ? 'bg-info text-dark' : (ped.estado == 'Entregado' ? 'bg-success' : 'bg-danger'))}">
                                <c:out value="${ped.estado}"/>
                            </span>
                        </td>
                        <td class="text-end">
                            <a href="${pageContext.request.contextPath}/pedido?id=${ped.idPedido}"
                               class="btn btn-sm btn-outline-primary">Ver detalle</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
