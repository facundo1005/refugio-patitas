package ar.edu.refugio.controller;

import ar.edu.refugio.exception.DatosException;
import ar.edu.refugio.model.EstadoAnimal;
import ar.edu.refugio.service.AnimalService;
import ar.edu.refugio.service.SolicitudService;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pantalla de inicio con un resumen del refugio.
 */
@Controller
@Path("/")
@RequestScoped
public class HomeController {

    private static final Logger LOG = Logger.getLogger(HomeController.class.getName());

    @Inject
    private Models models;

    @Inject
    private AnimalService animalService;

    @Inject
    private SolicitudService solicitudService;

    @GET
    public String inicio() {
        try {
            Map<String, Integer> conteo = new LinkedHashMap<>();
            int total = 0;
            for (Map.Entry<EstadoAnimal, Integer> e : animalService.contarPorEstado().entrySet()) {
                conteo.put(e.getKey().name(), e.getValue());
                total += e.getValue();
            }
            models.put("conteo", conteo);
            models.put("totalAnimales", total);
            models.put("pendientes", solicitudService.contarPendientes());
        } catch (DatosException e) {
            LOG.log(Level.SEVERE, e.getMessage(), e);
            models.put("errorGeneral", e.getMessage());
        }
        return "inicio.jsp";
    }
}
