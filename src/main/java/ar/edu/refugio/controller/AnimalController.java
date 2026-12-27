package ar.edu.refugio.controller;

import ar.edu.refugio.controller.form.AnimalForm;
import ar.edu.refugio.exception.DatosException;
import ar.edu.refugio.exception.NegocioException;
import ar.edu.refugio.model.Animal;
import ar.edu.refugio.model.EstadoAnimal;
import ar.edu.refugio.service.AnimalService;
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
 * Controlador de la gestión de animales (alta, baja, modificación y listado).
 */
@Controller
@Path("animales")
@RequestScoped
public class AnimalController {

    private static final Logger LOG = Logger.getLogger(AnimalController.class.getName());

    private static final String VISTA_LISTA = "animales/lista.jsp";
    private static final String VISTA_FORM = "animales/formulario.jsp";
    private static final String REDIRECT_LISTA = "redirect:/animales";

    @Inject
    private Models models;

    @Inject
    private BindingResult bindingResult;

    @Inject
    private Mensajes mensajes;

    @Inject
    private AnimalService animalService;

    // ------------------------------------------------------------------
    //  Listado con filtros
    // ------------------------------------------------------------------

    @GET
    public String listar(@QueryParam("especie") String especie, @QueryParam("estado") String estado) {
        Integer especieId = Errores.aEntero(especie);
        EstadoAnimal estadoFiltro = EstadoAnimal.desdeTexto(estado);

        boolean especieInvalida = especie != null && !especie.isBlank() && especieId == null;
        boolean estadoInvalido = estado != null && !estado.isBlank() && estadoFiltro == null;
        if (especieInvalida || estadoInvalido) {
            models.put("errorGeneral", "El filtro indicado no es válido y fue ignorado.");
        }

        models.put("estados", EstadoAnimal.values());
        models.put("filtroEspecie", especieId);
        models.put("filtroEstado", estadoFiltro == null ? "" : estadoFiltro.name());
        try {
            models.put("especies", animalService.listarEspecies());
            models.put("animales", animalService.listar(especieId, estadoFiltro));
        } catch (DatosException e) {
            registrarError(e);
        }
        return VISTA_LISTA;
    }

    // ------------------------------------------------------------------
    //  Alta
    // ------------------------------------------------------------------

    @GET
    @Path("nuevo")
    public String nuevo() {
        return mostrarFormulario(new AnimalForm(), null, Map.of());
    }

    @POST
    @Path("nuevo")
    public String crear(@Valid @BeanParam AnimalForm form) {
        if (bindingResult.isFailed()) {
            return mostrarFormulario(form, null, Errores.desde(bindingResult));
        }
        try {
            Animal animal = form.aAnimal();
            animalService.crear(animal);
            mensajes.setExito("Se agregó el animal \"" + animal.getNombre() + "\".");
            return REDIRECT_LISTA;
        } catch (NegocioException e) {
            models.put("errorGeneral", e.getMessage());
        } catch (DatosException e) {
            registrarError(e);
        }
        return mostrarFormulario(form, null, Map.of());
    }

    // ------------------------------------------------------------------
    //  Modificación
    // ------------------------------------------------------------------

    @GET
    @Path("{id: \\d{1,9}}/editar")
    public String editar(@PathParam("id") int id) {
        try {
            Animal animal = animalService.buscar(id);
            return mostrarFormulario(AnimalForm.desde(animal), animal, Map.of());
        } catch (NegocioException | DatosException e) {
            mensajes.setError(e.getMessage());
            return REDIRECT_LISTA;
        }
    }

    @POST
    @Path("{id: \\d{1,9}}/editar")
    public String modificar(@PathParam("id") int id, @Valid @BeanParam AnimalForm form) {
        Animal existente;
        try {
            existente = animalService.buscar(id);
        } catch (NegocioException | DatosException e) {
            mensajes.setError(e.getMessage());
            return REDIRECT_LISTA;
        }

        if (bindingResult.isFailed()) {
            return mostrarFormulario(form, existente, Errores.desde(bindingResult));
        }
        try {
            Animal animal = form.aAnimal();
            animal.setId(id);
            animalService.modificar(animal);
            mensajes.setExito("Se actualizaron los datos de \"" + animal.getNombre() + "\".");
            return REDIRECT_LISTA;
        } catch (NegocioException e) {
            models.put("errorGeneral", e.getMessage());
        } catch (DatosException e) {
            registrarError(e);
        }
        return mostrarFormulario(form, existente, Map.of());
    }

    // ------------------------------------------------------------------
    //  Baja
    // ------------------------------------------------------------------

    @POST
    @Path("{id: \\d{1,9}}/eliminar")
    public String eliminar(@PathParam("id") int id) {
        try {
            String nombre = animalService.eliminar(id);
            mensajes.setExito("Se eliminó el animal \"" + nombre + "\".");
        } catch (NegocioException | DatosException e) {
            if (e instanceof DatosException) {
                LOG.log(Level.SEVERE, e.getMessage(), e);
            }
            mensajes.setError(e.getMessage());
        }
        return REDIRECT_LISTA;
    }

    // ------------------------------------------------------------------
    //  Auxiliares
    // ------------------------------------------------------------------

    private String mostrarFormulario(AnimalForm form, Animal animal, Map<String, String> errores) {
        models.put("form", form);
        models.put("animal", animal);       // null en el alta
        models.put("errores", errores);
        try {
            models.put("especies", animalService.listarEspecies());
        } catch (DatosException e) {
            registrarError(e);
        }
        return VISTA_FORM;
    }

    private void registrarError(DatosException e) {
        LOG.log(Level.SEVERE, e.getMessage(), e);
        models.put("errorGeneral", e.getMessage());
    }
}
