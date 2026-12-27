<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Página de error genérica. No muestra detalles técnicos (trazas) al usuario:
  sólo un mensaje amigable según el código HTTP.
--%>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}" />
<c:set var="titulo" value="Error" />
<c:set var="seccion" value="" />
<c:set var="sinMensajes" value="true" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<section class="pagina-error">
    <h1>
        <c:choose>
            <c:when test="${codigo == 403}">Acceso denegado</c:when>
            <c:when test="${codigo == 404}">Página no encontrada</c:when>
            <c:when test="${codigo == 400 || codigo == 405}">Pedido inválido</c:when>
            <c:otherwise>Ocurrió un error inesperado</c:otherwise>
        </c:choose>
    </h1>
    <p>
        <c:choose>
            <c:when test="${codigo == 403}">
                El formulario expiró o no es válido (protección CSRF).
                Vuelva a la página anterior, recárguela e intente nuevamente.
            </c:when>
            <c:when test="${codigo == 404}">La dirección solicitada no existe.</c:when>
            <c:when test="${codigo == 400 || codigo == 405}">El pedido enviado no es válido.</c:when>
            <c:otherwise>Por favor, intente nuevamente más tarde.</c:otherwise>
        </c:choose>
    </p>
    <a class="boton" href="${base}/">Volver al inicio</a>
</section>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
