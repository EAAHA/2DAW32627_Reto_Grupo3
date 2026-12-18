<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="Pedido #${pedido.idPedido} - Mercadillo Grupo 3"/>
</jsp:include>

<c:set var="esComprador" value="${sessionScope.usuarioLogueado.idUsuario == pedido.idComprador}"/>
<c:set var="esVendedor" value="${sessionScope.usuarioLogueado.idUsuario == pedido.idVendedor}"/>

<div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
    <div>
        <h1 class="h3 mb-0">Pedido #${pedido.idPedido}</h1>
        <p class="text-muted small mb-0">Realizado el ${pedido.fechaFormateada}</p>
    </div>
    <span class="badge fs-6 ${pedido.estado == 'Pendiente' ? 'bg-warning text-dark' : (pedido.estado == 'Aceptado' ? 'bg-info text-dark' : (pedido.estado == 'Entregado' ? 'bg-success' : 'bg-danger'))}">
        Estado: <c:out value="${pedido.estado}"/>
    </span>
</div>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="card-header bg-white fw-semibold">Artículos del pedido</div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th>Producto</th>
                        <th>Cantidad</th>
                        <th class="text-end">Precio compra</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="det" items="${pedido.detalles}">
                        <tr>
                            <td>
                                <div class="d-flex align-items-center gap-2">
                                    <img src="${pageContext.request.contextPath}/${det.imagenProducto}"
                                         alt="<c:out value='${det.tituloProducto}'/>"
                                         width="44" height="44" class="rounded border" style="object-fit: cover;">
                                    <a href="${pageContext.request.contextPath}/producto?id=${det.idProducto}" class="text-decoration-none fw-semibold">
                                        <c:out value="${det.tituloProducto}"/>
                                    </a>
                                </div>
                            </td>
                            <td>${det.cantidad}</td>
                            <td class="text-end fw-bold">
                                <fmt:formatNumber value="${det.precioUnitario}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot class="table-light">
                    <tr>
                        <td colspan="2" class="text-end fw-bold">Total:</td>
                        <td class="text-end fs-5 fw-bold text-primary">
                            <fmt:formatNumber value="${pedido.total}" type="number" minFractionDigits="2" maxFractionDigits="2"/> €
                        </td>
                    </tr>
                    </tfoot>
                </table>
            </div>
        </div>
    </div>

    <div class="col-lg-4">
        <div class="card shadow-sm mb-3">
            <div class="card-header bg-white fw-semibold">Participantes</div>
            <div class="card-body small">
                <p class="mb-2"><strong>Comprador:</strong> <c:out value="${pedido.nombreComprador}"/></p>
                <p class="mb-0"><strong>Vendedor:</strong> <c:out value="${pedido.nombreVendedor}"/></p>
            </div>
        </div>

        <div class="card shadow-sm">
            <div class="card-header bg-white fw-semibold">Acciones disponibles</div>
            <div class="card-body d-grid gap-2">
                <c:if test="${esVendedor && pedido.estado == 'Pendiente'}">
                    <form method="post" action="${pageContext.request.contextPath}/pedido/estado">
                        <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                        <input type="hidden" name="nuevoEstado" value="Aceptado">
                        <button type="submit" class="btn btn-success w-100">
                            <i class="bi bi-check-lg me-1"></i>Aceptar pedido
                        </button>
                    </form>
                </c:if>

                <c:if test="${esComprador && pedido.estado == 'Aceptado'}">
                    <form method="post" action="${pageContext.request.contextPath}/pedido/estado">
                        <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                        <input type="hidden" name="nuevoEstado" value="Entregado">
                        <button type="submit" class="btn btn-primary w-100">
                            <i class="bi bi-box-seam me-1"></i>Confirmar recepción
                        </button>
                    </form>
                </c:if>

                <c:if test="${(esComprador || esVendedor) && (pedido.estado == 'Pendiente' || pedido.estado == 'Aceptado')}">
                    <form method="post" action="${pageContext.request.contextPath}/pedido/estado"
                          onsubmit="return confirm('¿Seguro que deseas cancelar el pedido? Los artículos volverán a estar Disponibles.');">
                        <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                        <input type="hidden" name="nuevoEstado" value="Cancelado">
                        <button type="submit" class="btn btn-outline-danger w-100">
                            <i class="bi bi-x-circle me-1"></i>Cancelar pedido
                        </button>
                    </form>
                </c:if>

                <c:if test="${pedido.estado == 'Entregado' || pedido.estado == 'Cancelado'}">
                    <p class="text-muted small mb-0">Este pedido está cerrado y no admite más cambios de estado.</p>
                </c:if>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
