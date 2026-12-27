<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Nueva solicitud" />
<c:set var="seccion" value="solicitudes" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<div class="cabecera-pagina">
    <h1>Nueva solicitud de adopción</h1>
</div>

<c:if test="${not empty errores}">
    <div class="alerta alerta--error" role="alert">Revise los datos marcados en el formulario.</div>
</c:if>

<c:choose>
    <c:when test="${empty disponibles}">
        <p class="vacio">
            En este momento no hay animales disponibles para adopción
            (todos están en proceso de adopción o ya fueron adoptados).
        </p>
        <a class="boton boton--secundario" href="${base}/animales">Volver a animales</a>
    </c:when>
    <c:otherwise>
        <form class="formulario" method="post" action="${base}/solicitudes/nueva" novalidate>
            <%@ include file="/WEB-INF/views/comun/csrf.jspf" %>

            <fieldset>
                <legend>Animal</legend>
                <div class="campo ${not empty errores.animalId ? 'campo--error' : ''}">
                    <label for="animalId">Animal a adoptar *</label>
                    <select id="animalId" name="animalId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="a" items="${disponibles}">
                            <option value="${a.id}" ${form.animalId == a.id.toString() ? 'selected' : ''}>
                                <c:out value="${a.nombre}" /> - <c:out value="${a.especie.nombre}" />, <c:out value="${a.edadTexto}" />
                            </option>
                        </c:forEach>
                    </select>
                    <span class="campo__ayuda">Sólo se listan los animales disponibles.</span>
                    <c:if test="${not empty errores.animalId}"><span class="campo__error"><c:out value="${errores.animalId}" /></span></c:if>
                </div>
            </fieldset>

            <fieldset>
                <legend>Datos del adoptante</legend>
                <div class="fila">
                    <div class="campo ${not empty errores.nombre ? 'campo--error' : ''}">
                        <label for="nombre">Nombre *</label>
                        <input type="text" id="nombre" name="nombre" maxlength="60" required
                               value="${fn:escapeXml(form.nombre)}">
                        <c:if test="${not empty errores.nombre}"><span class="campo__error"><c:out value="${errores.nombre}" /></span></c:if>
                    </div>
                    <div class="campo ${not empty errores.apellido ? 'campo--error' : ''}">
                        <label for="apellido">Apellido *</label>
                        <input type="text" id="apellido" name="apellido" maxlength="60" required
                               value="${fn:escapeXml(form.apellido)}">
                        <c:if test="${not empty errores.apellido}"><span class="campo__error"><c:out value="${errores.apellido}" /></span></c:if>
                    </div>
                </div>
                <div class="fila">
                    <div class="campo ${not empty errores.documento ? 'campo--error' : ''}">
                        <label for="documento">Documento (DNI) *</label>
                        <input type="text" id="documento" name="documento" maxlength="8" inputmode="numeric" required
                               placeholder="Sin puntos" value="${fn:escapeXml(form.documento)}">
                        <c:if test="${not empty errores.documento}"><span class="campo__error"><c:out value="${errores.documento}" /></span></c:if>
                    </div>
                    <div class="campo ${not empty errores.telefono ? 'campo--error' : ''}">
                        <label for="telefono">Teléfono *</label>
                        <input type="tel" id="telefono" name="telefono" maxlength="20" required
                               placeholder="Ej: 11 4567-8901" value="${fn:escapeXml(form.telefono)}">
                        <c:if test="${not empty errores.telefono}"><span class="campo__error"><c:out value="${errores.telefono}" /></span></c:if>
                    </div>
                </div>
                <div class="campo ${not empty errores.observaciones ? 'campo--error' : ''}">
                    <label for="observaciones">Observaciones</label>
                    <textarea id="observaciones" name="observaciones" rows="3" maxlength="500"><c:out value="${form.observaciones}" /></textarea>
                    <c:if test="${not empty errores.observaciones}"><span class="campo__error"><c:out value="${errores.observaciones}" /></span></c:if>
                </div>
            </fieldset>

            <p class="nota">* Campos obligatorios. Al registrar la solicitud, el animal pasa a "En proceso de adopción".</p>

            <div class="formulario__acciones">
                <button type="submit" class="boton">Registrar solicitud</button>
                <a class="boton boton--secundario" href="${base}/solicitudes">Cancelar</a>
            </div>
        </form>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
