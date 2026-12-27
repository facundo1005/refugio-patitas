<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="esEdicion" value="${not empty animal}" />
<c:set var="titulo" value="${esEdicion ? 'Editar animal' : 'Nuevo animal'}" />
<c:set var="seccion" value="animales" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<div class="cabecera-pagina">
    <h1>
        <c:choose>
            <c:when test="${esEdicion}">Editar animal: <c:out value="${animal.nombre}" /></c:when>
            <c:otherwise>Agregar animal</c:otherwise>
        </c:choose>
    </h1>
</div>

<c:if test="${not empty errores}">
    <div class="alerta alerta--error" role="alert">Revise los datos marcados en el formulario.</div>
</c:if>

<c:choose>
    <c:when test="${esEdicion}"><c:set var="accion" value="${base}/animales/${animal.id}/editar" /></c:when>
    <c:otherwise><c:set var="accion" value="${base}/animales/nuevo" /></c:otherwise>
</c:choose>

<form class="formulario" method="post" action="${accion}" novalidate>
    <%@ include file="/WEB-INF/views/comun/csrf.jspf" %>

    <div class="campo ${not empty errores.nombre ? 'campo--error' : ''}">
        <label for="nombre">Nombre *</label>
        <input type="text" id="nombre" name="nombre" maxlength="60" required
               value="${fn:escapeXml(form.nombre)}" autofocus>
        <c:if test="${not empty errores.nombre}"><span class="campo__error"><c:out value="${errores.nombre}" /></span></c:if>
    </div>

    <div class="campo ${not empty errores.especieId ? 'campo--error' : ''}">
        <label for="especieId">Especie *</label>
        <select id="especieId" name="especieId" required>
            <option value="">-- Seleccione --</option>
            <c:forEach var="e" items="${especies}">
                <option value="${e.id}" ${form.especieId == e.id.toString() ? 'selected' : ''}><c:out value="${e.nombre}" /></option>
            </c:forEach>
        </select>
        <c:if test="${not empty errores.especieId}"><span class="campo__error"><c:out value="${errores.especieId}" /></span></c:if>
    </div>

    <div class="campo ${not empty errores.edad ? 'campo--error' : ''}">
        <label for="edad">Edad (años) *</label>
        <input type="number" id="edad" name="edad" min="0" max="30" step="1" required
               value="${fn:escapeXml(form.edad)}">
        <span class="campo__ayuda">Use 0 para animales de menos de un año.</span>
        <c:if test="${not empty errores.edad}"><span class="campo__error"><c:out value="${errores.edad}" /></span></c:if>
    </div>

    <c:if test="${esEdicion}">
        <div class="campo">
            <span class="etiqueta">Estado actual</span>
            <span class="estado estado--${fn:toLowerCase(animal.estado.codigo)}"><c:out value="${animal.estado.descripcion}" /></span>
            <span class="campo__ayuda">El estado se actualiza automáticamente según las solicitudes de adopción.</span>
        </div>
    </c:if>

    <div class="formulario__acciones">
        <button type="submit" class="boton">Guardar</button>
        <a class="boton boton--secundario" href="${base}/animales">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
