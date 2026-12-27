<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Solicitudes de adopción" />
<c:set var="seccion" value="solicitudes" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<div class="cabecera-pagina">
    <h1>Solicitudes de adopción</h1>
    <a class="boton" href="${base}/solicitudes/nueva">+ Nueva solicitud</a>
</div>

<form class="filtros" method="get" action="${base}/solicitudes">
    <div class="campo">
        <label for="f-estado">Estado</label>
        <select id="f-estado" name="estado">
            <option value="">Todos</option>
            <c:forEach var="est" items="${estados}">
                <option value="${est.codigo}" ${filtroEstado == est.codigo ? 'selected' : ''}><c:out value="${est.descripcion}" /></option>
            </c:forEach>
        </select>
    </div>
    <div class="campo">
        <label for="f-animal">Animal</label>
        <select id="f-animal" name="animal">
            <option value="">Todos</option>
            <c:forEach var="a" items="${animales}">
                <option value="${a.id}" ${filtroAnimal == a.id ? 'selected' : ''}><c:out value="${a.nombre}" /> (<c:out value="${a.especie.nombre}" />)</option>
            </c:forEach>
        </select>
    </div>
    <div class="campo">
        <label for="f-documento">Documento del adoptante</label>
        <input type="text" id="f-documento" name="documento" maxlength="8" inputmode="numeric"
               placeholder="Ej: 30111222" value="${fn:escapeXml(filtroDocumento)}">
    </div>
    <div class="filtros__acciones">
        <button type="submit" class="boton">Filtrar</button>
        <a class="boton boton--secundario" href="${base}/solicitudes">Limpiar</a>
    </div>
</form>

<c:choose>
    <c:when test="${empty solicitudes}">
        <p class="vacio">No hay solicitudes que coincidan con los filtros seleccionados.</p>
    </c:when>
    <c:otherwise>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Fecha</th>
                    <th>Animal</th>
                    <th>Adoptante</th>
                    <th>Documento</th>
                    <th>Teléfono</th>
                    <th>Observaciones</th>
                    <th>Estado</th>
                    <th class="tabla__acciones">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${solicitudes}">
                    <tr>
                        <td><c:out value="${s.id}" /></td>
                        <td class="sin-corte"><c:out value="${s.fechaSolicitudTexto}" /></td>
                        <td>
                            <strong><c:out value="${s.animal.nombre}" /></strong>
                            <span class="texto-suave">(<c:out value="${s.animal.especie.nombre}" />)</span>
                        </td>
                        <td><c:out value="${s.nombreCompleto}" /></td>
                        <td><c:out value="${s.documento}" /></td>
                        <td class="sin-corte"><c:out value="${s.telefono}" /></td>
                        <td class="observaciones"><c:out value="${s.observaciones}" default="-" /></td>
                        <td>
                            <span class="estado estado--${fn:toLowerCase(s.estado.codigo)}"><c:out value="${s.estado.descripcion}" /></span>
                            <c:if test="${not s.pendiente}">
                                <span class="texto-suave bloque"><c:out value="${s.fechaResolucionTexto}" /></span>
                            </c:if>
                        </td>
                        <td class="tabla__acciones">
                            <c:if test="${s.pendiente}">
                                <form class="en-linea js-confirmar" method="post" action="${base}/solicitudes/${s.id}/aprobar"
                                      data-confirmar="¿Aprobar la solicitud? ${fn:escapeXml(s.animal.nombre)} quedará marcado como adoptado.">
                                    <%@ include file="/WEB-INF/views/comun/csrf.jspf" %>
                                    <button type="submit" class="boton boton--chico boton--exito">Aprobar</button>
                                </form>
                                <form class="en-linea js-confirmar" method="post" action="${base}/solicitudes/${s.id}/rechazar"
                                      data-confirmar="¿Rechazar la solicitud? ${fn:escapeXml(s.animal.nombre)} volverá a estar disponible.">
                                    <%@ include file="/WEB-INF/views/comun/csrf.jspf" %>
                                    <button type="submit" class="boton boton--chico boton--secundario">Rechazar</button>
                                </form>
                                <form class="en-linea js-confirmar" method="post" action="${base}/solicitudes/${s.id}/eliminar"
                                      data-confirmar="¿Eliminar la solicitud? ${fn:escapeXml(s.animal.nombre)} volverá a estar disponible.">
                                    <%@ include file="/WEB-INF/views/comun/csrf.jspf" %>
                                    <button type="submit" class="boton boton--chico boton--peligro">Eliminar</button>
                                </form>
                            </c:if>
                            <c:if test="${not s.pendiente}"><span class="texto-suave">Sin acciones</span></c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="nota">Total: <c:out value="${fn:length(solicitudes)}" /> solicitud(es).
            Sólo las solicitudes pendientes pueden aprobarse, rechazarse o eliminarse.</p>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
