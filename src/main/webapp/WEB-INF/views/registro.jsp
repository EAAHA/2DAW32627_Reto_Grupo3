<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="Registro - Mercadillo Grupo 3"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-md-6">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-3 text-center"><i class="bi bi-person-plus me-2"></i>Crear cuenta</h1>
                <form method="post" action="${pageContext.request.contextPath}/registro">
                    <div class="mb-3">
                        <label for="nombreUsuario" class="form-label">Nombre de usuario</label>
                        <input type="text" class="form-control" id="nombreUsuario" name="nombreUsuario"
                               value="<c:out value='${nombreUsuario}'/>" minlength="3" maxlength="50" required>
                    </div>
                    <div class="mb-3">
                        <label for="email" class="form-label">Correo electrónico</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="<c:out value='${email}'/>" maxlength="100" required>
                    </div>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="password" class="form-label">Contraseña (mín. 6 caracteres)</label>
                            <input type="password" class="form-control" id="password" name="password" minlength="6" required>
                        </div>
                        <div class="col-md-6 mb-3">
                            <label for="passwordConfirm" class="form-label">Repetir contraseña</label>
                            <input type="password" class="form-control" id="passwordConfirm" name="passwordConfirm" minlength="6" required>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label for="descripcion" class="form-label">Descripción breve (opcional)</label>
                        <textarea class="form-control" id="descripcion" name="descripcion" rows="2" maxlength="300"><c:out value="${descripcion}"/></textarea>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Registrarme</button>
                </form>
                <hr>
                <p class="text-center small mb-0">
                    ¿Ya tienes cuenta? <a href="${pageContext.request.contextPath}/login">Inicia sesión</a>
                </p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
