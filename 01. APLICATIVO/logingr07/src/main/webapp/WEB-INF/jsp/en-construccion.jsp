<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Vista genérica para procesos y tablas que aún no se desarrollan (ver EnConstruccionControlador).
     Aparecen en el menú dinámico según los permisos del perfil, pero muestran esta página. --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@ include file="fragmentos/head.jspf" %>
</head>
<body data-contexto="${pageContext.request.contextPath}">
<%@ include file="fragmentos/app-inicio.jspf" %>

<div class="panel construccion">
    <img class="construccion-img" src="${ctx}/img/en-construccion.jpg" alt="Página en construcción">
    <div class="antetitulo"><c:out value="${subsistema}"/></div>
    <h2><c:out value="${titulo}"/></h2>
    <p class="text-suave mx-auto" style="max-width:560px">
        Esta opción está <strong>en construcción</strong>. Ya forma parte del menú y de los permisos del perfil,
        pero su pantalla y sus tablas se desarrollarán en una próxima entrega.
    </p>
    <div class="construccion-barra"><span></span></div>
    <a class="btn btn-sigh mt-3" href="${ctx}/inicio"><i class="bi bi-house-door mr-1"></i> Volver al inicio</a>
</div>

<%@ include file="fragmentos/app-fin.jspf" %>
</body>
</html>
