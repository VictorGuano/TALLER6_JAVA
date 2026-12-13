/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Subsistema de Personal
 */
package ec.edu.monster.G07.logingr07.controlador;

import ec.edu.monster.G07.logingr07.config.SeguridadInterceptor;
import ec.edu.monster.G07.logingr07.dto.EmpleadoFichaDTO;
import ec.edu.monster.G07.logingr07.dto.EmpleadoFormDTO;
import ec.edu.monster.G07.logingr07.dto.UsuarioSesion;
import ec.edu.monster.G07.logingr07.servicio.CargoServicio;
import ec.edu.monster.G07.logingr07.servicio.EmpleadoServicio;
import ec.edu.monster.G07.logingr07.servicio.FotoEmpleadoServicio;
import ec.edu.monster.G07.logingr07.utils.SeguridadUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;

/**
 * API JSON de empleados.jsp (opción P003 «Mantenimiento de empleados»). DELETE hace borrado lógico.
 */
@RestController
@RequestMapping("/personal/empleados/api")
public class EmpleadoApiControlador {

    private final EmpleadoServicio empleadoServicio;
    private final CargoServicio cargoServicio;
    private final FotoEmpleadoServicio fotoServicio;

    public EmpleadoApiControlador(EmpleadoServicio empleadoServicio, CargoServicio cargoServicio,
            FotoEmpleadoServicio fotoServicio) {
        this.empleadoServicio = empleadoServicio;
        this.cargoServicio = cargoServicio;
        this.fotoServicio = fotoServicio;
    }

    @GetMapping
    public List<EmpleadoFichaDTO> listar() {
        return empleadoServicio.listar();
    }

    /** Combos del formulario y el código que tendrá el próximo empleado. */
    @GetMapping("/catalogos")
    public Map<String, Object> catalogos() {
        return Map.of(
                "generos", empleadoServicio.generos(),
                "estadosCiviles", empleadoServicio.estadosCiviles(),
                "tiposSangre", empleadoServicio.tiposSangre(),
                "niveles", empleadoServicio.niveles(),
                "parentescos", empleadoServicio.parentescos(),
                "cargos", cargoServicio.listar(),
                "siguienteCodigo", empleadoServicio.siguienteCodigo());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpleadoFichaDTO crear(@RequestBody EmpleadoFormDTO datos,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion actor, HttpServletRequest request) {
        return empleadoServicio.crear(datos, actor.getCodigoUsuario(), SeguridadUtil.ipCliente(request));
    }

    @PutMapping("/{codigo}")
    public Map<String, String> actualizar(@PathVariable String codigo, @RequestBody EmpleadoFormDTO datos,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion actor, HttpServletRequest request) {
        empleadoServicio.actualizar(codigo, datos, actor.getCodigoUsuario(), SeguridadUtil.ipCliente(request));
        return Map.of("mensaje", "Empleado actualizado");
    }

    @DeleteMapping("/{codigo}")
    public Map<String, String> borrar(@PathVariable String codigo,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion actor, HttpServletRequest request) {
        empleadoServicio.borrar(codigo, actor.getCodigoUsuario(), SeguridadUtil.ipCliente(request));
        return Map.of("mensaje", "Empleado desactivado");
    }

    /** Foto del empleado (bytes de la imagen) o 404 si aún no tiene. */
    @GetMapping("/{codigo}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable String codigo) {
        return fotoServicio.buscar(codigo)
                .map(f -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(f.getTipo()))
                        .cacheControl(CacheControl.noCache())
                        .body(f.getImagen()))
                .orElse(ResponseEntity.notFound().build());
    }

    /** Sube o reemplaza la foto (multipart, campo «foto»). */
    @PostMapping("/{codigo}/foto")
    public Map<String, String> subirFoto(@PathVariable String codigo, @RequestParam("foto") MultipartFile foto,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion actor, HttpServletRequest request) {
        fotoServicio.guardar(codigo, foto, actor.getCodigoUsuario(), SeguridadUtil.ipCliente(request));
        return Map.of("mensaje", "Foto guardada");
    }

    @DeleteMapping("/{codigo}/foto")
    public Map<String, String> quitarFoto(@PathVariable String codigo,
            @SessionAttribute(SeguridadInterceptor.USUARIO_SESION) UsuarioSesion actor, HttpServletRequest request) {
        fotoServicio.quitar(codigo, actor.getCodigoUsuario(), SeguridadUtil.ipCliente(request));
        return Map.of("mensaje", "Foto quitada");
    }
}
