<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Historial de adopciones" />
<c:set var="seccion" value="historial" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<div class="cabecera-pagina">
    <h1>Historial de adopciones</h1>
</div>

<c:choose>
    <c:when test="${empty adopciones}">
        <p class="vacio">Todavía no se registraron adopciones.</p>
    </c:when>
    <c:otherwise>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                <tr>
                    <th>Fecha de adopción</th>
                    <th>Animal</th>
                    <th>Especie</th>
                    <th>Adoptante</th>
                    <th>Documento</th>
                    <th>Teléfono</th>
                    <th>Fecha de solicitud</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${adopciones}">
                    <tr>
                        <td class="sin-corte"><strong><c:out value="${s.fechaResolucionTexto}" /></strong></td>
                        <td><c:out value="${s.animal.nombre}" /></td>
                        <td><c:out value="${s.animal.especie.nombre}" /></td>
                        <td><c:out value="${s.nombreCompleto}" /></td>
                        <td><c:out value="${s.documento}" /></td>
                        <td class="sin-corte"><c:out value="${s.telefono}" /></td>
                        <td class="sin-corte"><c:out value="${s.fechaSolicitudTexto}" /></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="nota">Total: <c:out value="${fn:length(adopciones)}" /> adopción(es) realizadas.</p>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
