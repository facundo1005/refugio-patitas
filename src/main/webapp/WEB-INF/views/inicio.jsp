<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Inicio" />
<c:set var="seccion" value="inicio" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<section class="portada">
    <h1>Gestión del refugio</h1>
    <p>Administrá los animales del refugio y sus solicitudes de adopción desde un solo lugar.</p>
</section>

<c:if test="${not empty conteo}">
    <section class="tarjetas">
        <a class="tarjeta" href="${base}/animales">
            <span class="tarjeta__numero"><c:out value="${totalAnimales}" /></span>
            <span class="tarjeta__texto">Animales en total</span>
        </a>
        <a class="tarjeta tarjeta--disponible" href="${base}/animales?estado=DISPONIBLE">
            <span class="tarjeta__numero"><c:out value="${conteo['DISPONIBLE']}" /></span>
            <span class="tarjeta__texto">Disponibles</span>
        </a>
        <a class="tarjeta tarjeta--proceso" href="${base}/animales?estado=EN_PROCESO">
            <span class="tarjeta__numero"><c:out value="${conteo['EN_PROCESO']}" /></span>
            <span class="tarjeta__texto">En proceso de adopción</span>
        </a>
        <a class="tarjeta tarjeta--adoptado" href="${base}/animales?estado=ADOPTADO">
            <span class="tarjeta__numero"><c:out value="${conteo['ADOPTADO']}" /></span>
            <span class="tarjeta__texto">Adoptados</span>
        </a>
        <a class="tarjeta tarjeta--pendiente" href="${base}/solicitudes?estado=PENDIENTE">
            <span class="tarjeta__numero"><c:out value="${pendientes}" /></span>
            <span class="tarjeta__texto">Solicitudes pendientes</span>
        </a>
    </section>
</c:if>

<section class="accesos">
    <a class="boton" href="${base}/animales/nuevo">+ Agregar animal</a>
    <a class="boton boton--secundario" href="${base}/solicitudes/nueva">+ Nueva solicitud</a>
    <a class="boton boton--secundario" href="${base}/solicitudes/historial">Ver historial de adopciones</a>
</section>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
