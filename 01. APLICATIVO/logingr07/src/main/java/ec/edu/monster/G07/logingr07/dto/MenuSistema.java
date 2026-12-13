/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Subsistema de Seguridad
 */
package ec.edu.monster.G07.logingr07.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Sección del menú lateral: un sistema (XESIS_SISTE) con sus opciones permitidas. Solo se crea
 * si el perfil tiene al menos una opción vigente del sistema (Taller 6: menú dinámico por perfil).
 */
public class MenuSistema implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String descripcion;
    private final String icono;
    private final List<OpcionMenu> opciones = new ArrayList<>();

    public MenuSistema(String codigo, String descripcion, String icono) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.icono = icono;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIcono() {
        return icono;
    }

    public List<OpcionMenu> getOpciones() {
        return opciones;
    }

    /** true si alguna opción de la sección es la pantalla actual: la sección se dibuja abierta. */
    public boolean contiene(String codigoOpcion) {
        return opciones.stream().anyMatch(o -> o.getCodigo().equals(codigoOpcion));
    }
}
