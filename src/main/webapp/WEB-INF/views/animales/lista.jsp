<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Animales" />
<c:set var="seccion" value="animales" />
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>

<div class="cabecera-pagina">
    <h1>Animales</h1>
    <a class="boton" href="${base}/animales/nuevo">+ Agregar animal</a>
</div>

<%-- Filtros (GET: no modifica datos, no necesita token CSRF) --%>
<form class="filtros" method="get" action="${base}/animales">
    <div class="campo">
        <label for="f-especie">Especie</label>
        <select id="f-especie" name="especie">
            <option value="">Todas</option>
            <c:forEach var="e" items="${especies}">
                <option value="${e.id}" ${filtroEspecie == e.id ? 'selected' : ''}><c:out value="${e.nombre}" /></option>
            </c:forEach>
        </select>
    </div>
    <div class="campo">
        <label for="f-estado">Estado</label>
        <select id="f-estado" name="estado">
            <option value="">Todos</option>
            <c:forEach var="est" items="${estados}">
                <option value="${est.codigo}" ${filtroEstado == est.codigo ? 'selected' : ''}><c:out value="${est.descripcion}" /></option>
            </c:forEach>
        </select>
    </div>
    <div class="filtros__acciones">
        <button type="submit" class="boton">Filtrar</button>
        <a class="boton boton--secundario" href="${base}/animales">Limpiar</a>
    </div>
</form>

<c:choose>
    <c:when test="${empty animales}">
        <p class="vacio">No hay animales que coincidan con los filtros seleccionados.</p>
    </c:when>
    <c:otherwise>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Nombre</th>
                    <th>Especie</th>
                    <th>Edad</th>
                    <th>Estado</th>
                    <th class="tabla__acciones">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="a" items="${animales}">
                    <tr>
                        <td><c:out value="${a.id}" /></td>
                        <td><strong><c:out value="${a.nombre}" /></strong></td>
                        <td><c:out value="${a.especie.nombre}" /></td>
                        <td><c:out value="${a.edadTexto}" /></td>
                        <td>
                            <span class="estado estado--${fn:toLowerCase(a.estado.codigo)}">
                                <c:out value="${a.estado.descripcion}" />
                            </span>
                        </td>
                        <td class="tabla__acciones">
                            <c:if test="${a.disponible}">
                                <a class="boton boton--chico" href="${base}/solicitudes/nueva?animal=${a.id}">Solicitar adopción</a>
                            </c:if>
                            <a class="boton boton--chico boton--secundario" href="${base}/solicitudes?animal=${a.id}">Solicitudes</a>
                            <a class="boton boton--chico boton--secundario" href="${base}/animales/${a.id}/editar">Editar</a>
                            <form class="en-linea js-confirmar" method="post" action="${base}/animales/${a.id}/eliminar"
                                  data-confirmar="¿Seguro que desea eliminar a ${fn:escapeXml(a.nombre)}?">
                                <%@ include file="/WEB-INF/views/comun/csrf.jspf" %>
                                <button type="submit" class="boton boton--chico boton--peligro">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="nota">Total: <c:out value="${fn:length(animales)}" /> animal(es).
            Sólo se pueden eliminar animales sin solicitudes de adopción registradas.</p>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
