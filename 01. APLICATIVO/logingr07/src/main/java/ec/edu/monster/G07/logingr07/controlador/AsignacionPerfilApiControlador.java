/*
 * SIGH - Hospital General Monster Salud
 * Taller 4 - Asignar usuarios a perfil - Grupo GR07
 * Subsistema de Seguridad
 */
package ec.edu.monster.G07.logingr07.controlador;

import ec.edu.monster.G07.logingr07.config.SeguridadInterceptor;
import ec.edu.monster.G07.logingr07.dto.AsignacionPerfilDTO;
import ec.edu.monster.G07.logingr07.dto.UsuarioSesion;
import ec.edu.monster.G07.logingr07.servicio.AsignacionPerfilServicio;
import ec.edu.monster.G07.logingr07.utils.SeguridadUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * API JSON de asignacion-perfiles.jsp (opción S004). Está bajo /seguridad/asignacion, así que el
 * SeguridadInterceptor exige la opción S004 también para estas llamadas.
 */
@RestController
@RequestMapping("/seguridad/asignacion/api")
public class AsignacionPerfilApiControlador {

    private final AsignacionPerfilServicio servicio;

    public AsignacionPerfilApiControlador(AsignacionPerfilServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/perfiles")
    public List<AsignacionPerfilDTO.PerfilResumen> perfiles() {
        return servicio.perfiles();
    }

    @GetMapping("/{perfil}")
    public AsignacionPerfilDTO picklist(@PathVariable String perfil) {
        return servicio.picklist(perfil);
    }

    @PutMapping("/{perfil}")
    public AsignacionPerfilDTO.Resultado guardar(@PathVariable String perfil, @RequestBody AsignacionPerfilDTO.Form datos,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion actor, HttpServletRequest request) {
        return servicio.guardar(perfil, datos.usuarios(), actor.getCodigoUsuario(), SeguridadUtil.ipCliente(request));
    }
}
