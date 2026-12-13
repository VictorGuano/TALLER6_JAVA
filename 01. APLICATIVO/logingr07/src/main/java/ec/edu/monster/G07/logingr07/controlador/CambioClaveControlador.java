/*
 * SIGH - Hospital General Monster Salud
 * Taller final - Grupo GR07
 * Subsistema de Seguridad - Proceso «Cambiar clave» (S008)
 */
package ec.edu.monster.G07.logingr07.controlador;

import ec.edu.monster.G07.logingr07.config.SeguridadInterceptor;
import ec.edu.monster.G07.logingr07.dto.UsuarioSesion;
import ec.edu.monster.G07.logingr07.servicio.CambioClaveServicio;
import ec.edu.monster.G07.logingr07.servicio.MenuServicio;
import ec.edu.monster.G07.logingr07.utils.SeguridadUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;

/** Página cambiar-clave.jsp y su API JSON. El permiso S008 lo verifica el SeguridadInterceptor. */
@Controller
public class CambioClaveControlador {

    private final MenuServicio menuServicio;
    private final CambioClaveServicio cambioClaveServicio;

    public CambioClaveControlador(MenuServicio menuServicio, CambioClaveServicio cambioClaveServicio) {
        this.menuServicio = menuServicio;
        this.cambioClaveServicio = cambioClaveServicio;
    }

    @GetMapping("/seguridad/cambiar-clave")
    public String pagina(@SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion usuario, Model model) {
        model.addAttribute("menu", menuServicio.menu(usuario.getCodigoUsuario()));
        return "cambiar-clave";
    }

    @PostMapping("/seguridad/cambiar-clave/api")
    @ResponseBody
    public Map<String, String> cambiar(@RequestBody Map<String, String> datos,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion usuario, HttpServletRequest request) {
        cambioClaveServicio.cambiar(usuario.getCodigoUsuario(), datos.get("actual"), datos.get("nueva"),
                datos.get("confirmacion"), SeguridadUtil.ipCliente(request));
        return Map.of("mensaje", "Contraseña actualizada");
    }
}
