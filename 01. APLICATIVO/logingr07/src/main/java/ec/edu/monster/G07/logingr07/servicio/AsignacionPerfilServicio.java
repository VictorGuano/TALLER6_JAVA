/*
 * SIGH - Hospital General Monster Salud
 * Taller 4 - Asignar usuarios a perfil - Grupo GR07
 * Subsistema de Seguridad
 */
package ec.edu.monster.G07.logingr07.servicio;

import ec.edu.monster.G07.logingr07.dto.AsignacionPerfilDTO;
import ec.edu.monster.G07.logingr07.dto.AsignacionPerfilDTO.PerfilResumen;
import ec.edu.monster.G07.logingr07.dto.AsignacionPerfilDTO.Resultado;
import ec.edu.monster.G07.logingr07.dto.AsignacionPerfilDTO.UsuarioItem;
import ec.edu.monster.G07.logingr07.dto.ReglaNegocioException;
import ec.edu.monster.G07.logingr07.modelo.Empleado;
import ec.edu.monster.G07.logingr07.modelo.Perfil;
import ec.edu.monster.G07.logingr07.modelo.UsuPer;
import ec.edu.monster.G07.logingr07.modelo.UsuPerId;
import ec.edu.monster.G07.logingr07.modelo.Usuario;
import ec.edu.monster.G07.logingr07.repository.PerfilRepository;
import ec.edu.monster.G07.logingr07.repository.UsuPerRepository;
import ec.edu.monster.G07.logingr07.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de la opción S004 «Asignar usuarios a perfil» (tabla XEUXP_USUPE).
 *
 * Reglas del SIGH:
 *  - Cada usuario tiene un solo perfil vigente: al asignarlo a otro perfil, el anterior se
 *    retira con fecha (XEUXP_FECRET) y queda en el historial; nunca se borra la fila.
 *  - Un usuario retirado del perfil queda «sin perfil» y no puede iniciar sesión hasta
 *    que se le asigne uno nuevo.
 *  - El administrador no puede cambiar su propio perfil ni dejar el perfil ADM sin usuarios.
 *  - No se asignan perfiles a cuentas inactivas.
 */
@Service
public class AsignacionPerfilServicio {

    public static final String PERFIL_ADMIN = "ADM";

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuPerRepository usuPerRepository;
    private final AuditoriaServicio auditoria;

    public AsignacionPerfilServicio(PerfilRepository perfilRepository, UsuarioRepository usuarioRepository,
            UsuPerRepository usuPerRepository, AuditoriaServicio auditoria) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuPerRepository = usuPerRepository;
        this.auditoria = auditoria;
    }

    /** Perfiles para la lista lateral, con cuántos usuarios vigentes tiene cada uno. */
    @Transactional(readOnly = true)
    public List<PerfilResumen> perfiles() {
        return perfilRepository.findAll().stream()
                .sorted(Comparator.comparing(Perfil::getCodigoPerfil))
                .map(p -> new PerfilResumen(p.getCodigoPerfil(), p.getDescripcionPerfil(), p.getObservaciones(),
                        usuPerRepository.countByIdCodigoPerfilAndFechaRetiroIsNull(p.getCodigoPerfil())))
                .toList();
    }

    /** Arma las dos listas del picklist para un perfil. */
    @Transactional(readOnly = true)
    public AsignacionPerfilDTO picklist(String codigoPerfil) {
        Perfil perfil = buscarPerfil(codigoPerfil);
        List<UsuarioItem> disponibles = new ArrayList<>();
        List<UsuarioItem> asignados = new ArrayList<>();
        usuarioRepository.findAll().stream()
                .sorted(Comparator.comparing(Usuario::getCodigoUsuario))
                .forEach(u -> {
                    Optional<UsuPer> vigente = perfilVigente(u.getCodigoUsuario());
                    UsuarioItem item = aItem(u, vigente);
                    boolean tienePerfil = vigente.map(up -> up.getPerfil().getCodigoPerfil().equals(perfil.getCodigoPerfil()))
                            .orElse(false);
                    (tienePerfil ? asignados : disponibles).add(item);
                });
        return new AsignacionPerfilDTO(perfil.getCodigoPerfil(), perfil.getDescripcionPerfil(), disponibles, asignados);
    }

    /**
     * Guarda el picklist: la lista recibida es la que debe quedar a la derecha.
     * Se comparan con los asignados actuales para saber a quién asignar y a quién retirar.
     */
    @Transactional
    public Resultado guardar(String codigoPerfil, List<String> usuarios, String actor, String ip) {
        Perfil perfil = buscarPerfil(codigoPerfil);
        Set<String> destino = new LinkedHashSet<>();
        if (usuarios != null) {
            usuarios.stream().filter(u -> u != null && !u.isBlank()).map(String::trim).forEach(destino::add);
        }

        Set<String> actuales = new LinkedHashSet<>();
        usuarioRepository.findAll().forEach(u -> perfilVigente(u.getCodigoUsuario())
                .filter(up -> up.getPerfil().getCodigoPerfil().equals(perfil.getCodigoPerfil()))
                .ifPresent(up -> actuales.add(u.getCodigoUsuario())));

        List<String> porAsignar = destino.stream().filter(u -> !actuales.contains(u)).toList();
        List<String> porRetirar = actuales.stream().filter(u -> !destino.contains(u)).toList();

        if (porAsignar.isEmpty() && porRetirar.isEmpty()) {
            throw new ReglaNegocioException("No hay cambios para guardar.");
        }
        if (PERFIL_ADMIN.equals(perfil.getCodigoPerfil()) && destino.isEmpty()) {
            throw new ReglaNegocioException("El perfil ADM debe tener al menos un usuario: el sistema no puede quedar sin administrador.");
        }
        if (porAsignar.contains(actor) || porRetirar.contains(actor)) {
            throw new ReglaNegocioException("No puede cambiar su propio perfil.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        for (String codigo : porAsignar) {
            Usuario usuario = buscarUsuario(codigo);
            if (AutenticacionServicio.ESTADO_INACTIVO.equals(usuario.getEstado().getCodigoEstado())) {
                throw new ReglaNegocioException("La cuenta «" + codigo + "» está inactiva: actívela antes de asignarle un perfil.");
            }
            String anterior = perfilVigente(codigo).map(up -> up.getPerfil().getCodigoPerfil()).orElse("sin perfil");
            asignar(usuario, perfil, ahora);
            auditoria.registrar(actor, "ASIGNAR PERFIL", "EXITOSO",
                    "Usuario " + codigo + ": " + anterior + " -> " + perfil.getCodigoPerfil(), ip);
        }
        for (String codigo : porRetirar) {
            for (UsuPer vigente : usuPerRepository.findByIdCodigoUsuarioAndFechaRetiroIsNull(codigo)) {
                vigente.setFechaRetiro(ahora);
                usuPerRepository.save(vigente);
            }
            auditoria.registrar(actor, "RETIRAR PERFIL", "EXITOSO",
                    "Usuario " + codigo + " retirado del perfil " + perfil.getCodigoPerfil() + " (queda sin perfil)", ip);
        }

        String mensaje = "Perfil " + perfil.getCodigoPerfil() + ": " + porAsignar.size() + " usuario(s) asignado(s) y "
                + porRetirar.size() + " retirado(s).";
        return new Resultado(porAsignar.size(), porRetirar.size(), mensaje);
    }

    /** Retira el perfil vigente (fecha de retiro) y asigna el nuevo, conservando el historial. */
    private void asignar(Usuario usuario, Perfil perfil, LocalDateTime ahora) {
        for (UsuPer vigente : usuPerRepository.findByIdCodigoUsuarioAndFechaRetiroIsNull(usuario.getCodigoUsuario())) {
            vigente.setFechaRetiro(ahora);
            usuPerRepository.save(vigente);
        }
        UsuPerId id = new UsuPerId(usuario.getCodigoUsuario(), perfil.getCodigoPerfil());
        UsuPer asignacion = usuPerRepository.findById(id).orElseGet(UsuPer::new);
        asignacion.setId(id);
        asignacion.setUsuario(usuario);
        asignacion.setPerfil(perfil);
        asignacion.setFechaAsignacion(ahora);
        asignacion.setFechaRetiro(null);
        usuPerRepository.save(asignacion);
        usuario.setFechaModificacion(ahora);
        usuarioRepository.save(usuario);
    }

    private Optional<UsuPer> perfilVigente(String codigoUsuario) {
        return usuPerRepository.findByIdCodigoUsuarioAndFechaRetiroIsNull(codigoUsuario).stream()
                .max(Comparator.comparing(UsuPer::getFechaAsignacion));
    }

    private UsuarioItem aItem(Usuario u, Optional<UsuPer> vigente) {
        Empleado e = u.getEmpleado();
        return new UsuarioItem(u.getCodigoUsuario(), e.getNombres() + " " + e.getApellidos(), e.getCedula(),
                u.getEstado().getCodigoEstado(), u.getEstado().getDescripcionEstado(),
                vigente.map(up -> up.getPerfil().getCodigoPerfil()).orElse(null),
                vigente.map(up -> up.getPerfil().getDescripcionPerfil()).orElse("Sin perfil"),
                vigente.map(UsuPer::getFechaAsignacion).orElse(null));
    }

    private Perfil buscarPerfil(String codigoPerfil) {
        return perfilRepository.findById(codigoPerfil == null ? "" : codigoPerfil.trim().toUpperCase())
                .orElseThrow(() -> new ReglaNegocioException("El perfil no existe."));
    }

    private Usuario buscarUsuario(String codigoUsuario) {
        return usuarioRepository.findById(codigoUsuario)
                .orElseThrow(() -> new ReglaNegocioException("La cuenta «" + codigoUsuario + "» no existe."));
    }
}
