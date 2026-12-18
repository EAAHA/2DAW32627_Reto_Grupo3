<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp">
    <jsp:param name="tituloPagina" value="Iniciar sesión - Mercadillo Grupo 3"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-md-5">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-3 text-center"><i class="bi bi-box-arrow-in-right me-2"></i>Iniciar sesión</h1>
                <form method="post" action="${pageContext.request.contextPath}/login">
                    <div class="mb-3">
                        <label for="identificador" class="form-label">Usuario o correo electrónico</label>
                        <input type="text" class="form-control" id="identificador" name="identificador"
                               value="<c:out value='${identificador}'/>" required autofocus>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Contraseña</label>
                        <input type="password" class="form-control" id="password" name="password" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Entrar</button>
                </form>
                <hr>
                <p class="text-center small mb-2">
                    ¿Aún no tienes cuenta?
                    <a href="${pageContext.request.contextPath}/registro">Regístrate aquí</a>
                </p>
                <div class="alert alert-light border small mb-0">
                    <strong>Usuarios de prueba (contraseña: <code>123456</code>):</strong><br>
                    <code>laura_lectora</code> &middot; <code>carlos_dev</code> &middot; <code>marta_libros</code> &middot; <code>diego_fantasia</code>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/includes/footer.jsp" %>
