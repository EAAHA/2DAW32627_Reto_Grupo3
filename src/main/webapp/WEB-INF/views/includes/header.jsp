<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${param.tituloPagina != null ? param.tituloPagina : 'Mercadillo Grupo 3'}"/></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; min-height: 100vh; display: flex; flex-direction: column; }
        main { flex: 1; }
        .card-producto { transition: transform .15s ease, box-shadow .15s ease; }
        .card-producto:hover { transform: translateY(-3px); box-shadow: 0 .5rem 1rem rgba(0,0,0,.1); }
        .img-portada { height: 220px; object-fit: cover; background-color: #eef1f4; }
    </style>
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/productos">
            <i class="bi bi-book-half me-1"></i> Mercadillo Grupo 3
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarPrincipal"
                aria-controls="navbarPrincipal" aria-expanded="false" aria-label="Mostrar menú">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarPrincipal">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/productos">Catálogo</a>
                </li>
                <c:if test="${not empty sessionScope.usuarioLogueado}">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/anuncio/nuevo">
                            <i class="bi bi-plus-circle me-1"></i>Publicar anuncio
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/mis-anuncios">Mis anuncios</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/mis-pedidos">Mis pedidos</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/pedidos-recibidos">Pedidos recibidos</a>
                    </li>
                </c:if>
            </ul>
            <div class="d-flex align-items-center gap-2">
                <c:choose>
                    <c:when test="${not empty sessionScope.usuarioLogueado}">
                        <a href="${pageContext.request.contextPath}/carrito" class="btn btn-outline-light btn-sm position-relative">
                            <i class="bi bi-cart3"></i> Carrito
                            <c:if test="${not empty sessionScope.carrito}">
                                <span class="badge bg-warning text-dark ms-1">${sessionScope.carrito.size()}</span>
                            </c:if>
                        </a>
                        <span class="text-white small mx-2">
                            <i class="bi bi-person-circle me-1"></i>
                            <c:out value="${sessionScope.usuarioLogueado.nombreUsuario}"/>
                        </span>
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-light btn-sm">Salir</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-light btn-sm">Iniciar sesión</a>
                        <a href="${pageContext.request.contextPath}/registro" class="btn btn-light btn-sm">Registrarse</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>

<main class="container py-4">
    <c:if test="${not empty sessionScope.mensajeExito}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i><c:out value="${sessionScope.mensajeExito}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
        </div>
        <c:remove var="mensajeExito" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.mensajeError}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${sessionScope.mensajeError}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
        </div>
        <c:remove var="mensajeError" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/>
        </div>
    </c:if>
