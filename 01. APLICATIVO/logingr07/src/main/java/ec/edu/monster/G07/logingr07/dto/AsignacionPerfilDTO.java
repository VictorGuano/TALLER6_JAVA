/*
 * SIGH - Hospital General Monster Salud
 * Taller 4 - Asignar usuarios a perfil - Grupo GR07
 * Subsistema de Seguridad
 */
package ec.edu.monster.G07.logingr07.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Datos del picklist de la opción S004 «Asignar usuarios a perfil»:
 * a la izquierda los usuarios disponibles y a la derecha los que tienen el perfil vigente.
 */
public record AsignacionPerfilDTO(
        String codigoPerfil,
        String descripcionPerfil,
        List<UsuarioItem> disponibles,
        List<UsuarioItem> asignados) {

    /** Un usuario dentro de una de las dos listas del picklist. */
    public record UsuarioItem(
            String codigoUsuario,
            String nombreEmpleado,
            String cedula,
            String codigoEstado,
            String descripcionEstado,
            String codigoPerfilActual,
            String perfilActual,
            LocalDateTime fechaAsignacion) {
    }

    /** Lo que envía la vista al guardar: los usuarios que deben quedar en la lista de la derecha. */
    public record Form(List<String> usuarios) {
    }

    /** Resumen de lo que cambió al guardar. */
    public record Resultado(int asignados, int retirados, String mensaje) {
    }

    /** Perfil para la lista lateral, con el número de usuarios vigentes. */
    public record PerfilResumen(String codigoPerfil, String descripcionPerfil, String observaciones, long usuariosActivos) {
    }
}
