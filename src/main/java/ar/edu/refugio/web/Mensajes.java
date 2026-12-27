package ar.edu.refugio.web;

import jakarta.inject.Named;
import jakarta.mvc.RedirectScoped;

import java.io.Serializable;

/**
 * Mensajes "flash": sobreviven a un redirect (patrón Post/Redirect/Get)
 * para mostrar al usuario el resultado de la operación en la página siguiente.
 * En las vistas se accede como ${mensajes.exito} y ${mensajes.error}.
 */
@Named("mensajes")
@RedirectScoped
public class Mensajes implements Serializable {

    private static final long serialVersionUID = 1L;

    private String exito;
    private String error;

    public String getExito() {
        return exito;
    }

    public void setExito(String exito) {
        this.exito = exito;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
