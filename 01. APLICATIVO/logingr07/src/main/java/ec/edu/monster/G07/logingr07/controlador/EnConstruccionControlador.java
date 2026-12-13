/*
 * SIGH - Hospital General Monster Salud
 * Taller final - Grupo GR07
 * Opciones del menú que aún no tienen pantalla propia
 */
package ec.edu.monster.G07.logingr07.controlador;

import ec.edu.monster.G07.logingr07.config.SeguridadInterceptor;
import ec.edu.monster.G07.logingr07.dto.UsuarioSesion;
import ec.edu.monster.G07.logingr07.modelo.Opcion;
import ec.edu.monster.G07.logingr07.servicio.MenuServicio;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Procesos y tablas que ya están en XEOPC_OPCIO (y por eso aparecen en el menú dinámico y en
 * Administrar perfiles) pero cuya pantalla aún no se desarrolla: todas muestran en-construccion.jsp.
 * El SeguridadInterceptor ya verificó que el perfil del usuario tenga la opción.
 * Al crear la pantalla real de una opción, quite su URL de esta lista.
 */
@Controller
public class EnConstruccionControlador {

    private final MenuServicio menuServicio;

    public EnConstruccionControlador(MenuServicio menuServicio) {
        this.menuServicio = menuServicio;
    }

    @GetMapping({
        // Personal
        "/personal/tipo-personal", "/personal/rol-pago", "/personal/factura",
        // Finanzas
        "/finanzas/bancos", "/finanzas/tipo-cuentas", "/finanzas/productos", "/finanzas/reportes",
        // Seguridad
        "/seguridad/sistemas", "/seguridad/perfiles-tabla", "/seguridad/opciones",
        // Gestión hospitalaria
        "/hospital/hospitales", "/hospital/especialidades", "/hospital/reportes"
    })
    public String enConstruccion(@SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion usuario,
            HttpServletRequest request, Model model) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        Optional<Opcion> opcion = menuServicio.opcionRequerida(ruta);
        model.addAttribute("menu", menuServicio.menu(usuario.getCodigoUsuario()));
        model.addAttribute("titulo", opcion.map(Opcion::getDescripcionOpcion).orElse("En construcción"));
        model.addAttribute("activo", opcion.map(Opcion::getCodigoOpcion).orElse(""));
        model.addAttribute("subsistema", opcion.map(o -> o.getSistema().getDescripcionSistema()
                + (o.getGrupo() != null ? " · " + o.getGrupo() : "")).orElse(""));
        return "en-construccion";
    }
}
