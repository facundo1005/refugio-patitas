package ar.edu.refugio.controller;

import ar.edu.refugio.controller.form.SolicitudForm;
import ar.edu.refugio.exception.DatosException;
import ar.edu.refugio.exception.NegocioException;
import ar.edu.refugio.model.EstadoSolicitud;
import ar.edu.refugio.model.Solicitud;
import ar.edu.refugio.service.AnimalService;
import ar.edu.refugio.service.SolicitudService;
import ar.edu.refugio.web.Errores;
import ar.edu.refugio.web.Mensajes;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.mvc.binding.BindingResult;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador de las solicitudes de adopción.
 */
@Controller
@Path("solicitudes")
@RequestScoped
public class SolicitudController {

    private static final Logger LOG = Logger.getLogger(SolicitudController.class.getName());

    private static final String VISTA_LISTA = "solicitudes/lista.jsp";
    private static final String VISTA_FORM = "solicitudes/formulario.jsp";
    private static final String VISTA_HISTORIAL = "solicitudes/historial.jsp";
    private static final String REDIRECT_LISTA = "redirect:/solicitudes";

    @Inject
    private Models models;

    @Inject
    private BindingResult bindingResult;

    @Inject
    private Mensajes mensajes;

    @Inject
    private SolicitudService solicitudService;

    @Inject
    private AnimalService animalService;

    // ------------------------------------------------------------------
    //  Listado con filtros (estado, animal, documento)
    // ------------------------------------------------------------------

    @GET
    public String listar(@QueryParam("estado") String estado,
                         @QueryParam("animal") String animal,
                         @QueryParam("documento") String documento) {
        EstadoSolicitud estadoFiltro = EstadoSolicitud.desdeTexto(estado);
        Integer animalId = Errores.aEntero(animal);
        String documentoFiltro = documento == null ? "" : documento.trim();

        boolean invalido = (estado != null && !estado.isBlank() && estadoFiltro == null)
                || (animal != null && !animal.isBlank() && animalId == null);
        if (!documentoFiltro.isEmpty() && !documentoFiltro.matches("\\d{1,8}")) {
            invalido = true;
            documentoFiltro = "";
        }
        if (invalido) {
            models.put("errorGeneral", "Algún filtro indicado no es válido y fue ignorado. "
                    + "El documento debe contener sólo números (hasta 8 dígitos).");
        }

        models.put("estados", EstadoSolicitud.values());
        models.put("filtroEstado", estadoFiltro == null ? "" : estadoFiltro.name());
        models.put("filtroAnimal", animalId);
        models.put("filtroDocumento", documentoFiltro);
        try {
            models.put("animales", animalService.listar(null, null));
            models.put("solicitudes", solicitudService.listar(estadoFiltro, animalId,
                    documentoFiltro.isEmpty() ? null : documentoFiltro));
        } catch (DatosException e) {
            registrarError(e);
        }
        return VISTA_LISTA;
    }

    // ------------------------------------------------------------------
    //  Nueva solicitud
    // ------------------------------------------------------------------

    @GET
    @Path("nueva")
    public String nueva(@QueryParam("animal") String animal) {
        SolicitudForm form = new SolicitudForm();
        Integer animalId = Errores.aEntero(animal);
        if (animalId != null) {
            form.setAnimalId(String.valueOf(animalId));   // preselecciona el animal
        }
        return mostrarFormulario(form, Map.of());
    }

    @POST
    @Path("nueva")
    public String crear(@Valid @BeanParam SolicitudForm form) {
        if (bindingResult.isFailed()) {
            return mostrarFormulario(form, Errores.desde(bindingResult));
        }
        try {
            Solicitud solicitud = form.aSolicitud();
            solicitudService.registrar(solicitud);
            mensajes.setExito("Se registró la solicitud de " + solicitud.getNombre() + " "
                    + solicitud.getApellido() + ". El animal quedó en proceso de adopción.");
            return REDIRECT_LISTA;
        } catch (NegocioException e) {
            models.put("errorGeneral", e.getMessage());
        } catch (DatosException e) {
            registrarError(e);
        }
        return mostrarFormulario(form, Map.of());
    }

    // ------------------------------------------------------------------
    //  Aprobar / rechazar / eliminar (sólo solicitudes pendientes)
    // ------------------------------------------------------------------

    @POST
    @Path("{id: \\d{1,9}}/aprobar")
    public String aprobar(@PathParam("id") int id) {
        try {
            solicitudService.aprobar(id);
            mensajes.setExito("Solicitud #" + id + " aprobada. El animal quedó marcado como adoptado.");
        } catch (NegocioException | DatosException e) {
            manejarErrorAccion(e);
        }
        return REDIRECT_LISTA;
    }

    @POST
    @Path("{id: \\d{1,9}}/rechazar")
    public String rechazar(@PathParam("id") int id) {
        try {
            solicitudService.rechazar(id);
            mensajes.setExito("Solicitud #" + id + " rechazada. El animal vuelve a estar disponible.");
        } catch (NegocioException | DatosException e) {
            manejarErrorAccion(e);
        }
        return REDIRECT_LISTA;
    }

    @POST
    @Path("{id: \\d{1,9}}/eliminar")
    public String eliminar(@PathParam("id") int id) {
        try {
            solicitudService.eliminar(id);
            mensajes.setExito("Solicitud #" + id + " eliminada. El animal vuelve a estar disponible.");
        } catch (NegocioException | DatosException e) {
            manejarErrorAccion(e);
        }
        return REDIRECT_LISTA;
    }

    // ------------------------------------------------------------------
    //  Historial de adopciones
    // ------------------------------------------------------------------

    @GET
    @Path("historial")
    public String historial() {
        try {
            models.put("adopciones", solicitudService.historialAdopciones());
        } catch (DatosException e) {
            registrarError(e);
        }
        return VISTA_HISTORIAL;
    }

    // ------------------------------------------------------------------
    //  Auxiliares
    // ------------------------------------------------------------------

    private String mostrarFormulario(SolicitudForm form, Map<String, String> errores) {
        models.put("form", form);
        models.put("errores", errores);
        try {
            models.put("disponibles", animalService.listarDisponibles());
        } catch (DatosException e) {
            registrarError(e);
        }
        return VISTA_FORM;
    }

    private void manejarErrorAccion(RuntimeException e) {
        if (e instanceof DatosException) {
            LOG.log(Level.SEVERE, e.getMessage(), e);
        }
        mensajes.setError(e.getMessage());
    }

    private void registrarError(DatosException e) {
        LOG.log(Level.SEVERE, e.getMessage(), e);
        models.put("errorGeneral", e.getMessage());
    }
}
