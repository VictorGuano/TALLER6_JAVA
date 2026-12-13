/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Subsistema de Seguridad
 */
package ec.edu.monster.G07.logingr07.servicio;

import ec.edu.monster.G07.logingr07.dto.MenuSistema;
import ec.edu.monster.G07.logingr07.dto.OpcionMenu;
import ec.edu.monster.G07.logingr07.modelo.Opcion;
import ec.edu.monster.G07.logingr07.repository.OpcionRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Construye el menú del usuario a partir de sus perfiles y opciones (RF-SEG-003) y decide si
 * una URL está permitida. Los permisos se leen de la base en cada solicitud, por eso una
 * revocación se aplica en la siguiente petición del usuario.
 */
@Service
public class MenuServicio {

    private static final Map<String, String> ICONOS_SISTEMA = Map.of(
            "SEG", "bi-shield-lock",
            "PER", "bi-person-badge",
            "REP", "bi-file-earmark-bar-graph",
            "FIN", "bi-wallet2",
            "HOS", "bi-hospital");

    private static final Map<String, String> ICONOS_OPCION = Map.ofEntries(
            Map.entry("S001", "bi-people"),
            Map.entry("S002", "bi-diagram-3"),
            Map.entry("S003", "bi-journal-text"),
            Map.entry("S004", "bi-person-check"),
            Map.entry("P001", "bi-building"),
            Map.entry("P002", "bi-briefcase"),
            Map.entry("P003", "bi-person-vcard"),
            Map.entry("P004", "bi-cash-stack"),
            Map.entry("P005", "bi-receipt"),
            Map.entry("P006", "bi-person-lines-fill"),
            Map.entry("F001", "bi-bank"),
            Map.entry("F002", "bi-credit-card-2-front"),
            Map.entry("F003", "bi-box-seam"),
            Map.entry("F004", "bi-graph-up"),
            Map.entry("S005", "bi-hdd-stack"),
            Map.entry("S006", "bi-person-badge"),
            Map.entry("S007", "bi-ui-checks-grid"),
            Map.entry("S008", "bi-key"),
            Map.entry("H001", "bi-hospital"),
            Map.entry("H002", "bi-heart-pulse"),
            Map.entry("H003", "bi-clipboard-data"),
            Map.entry("R001", "bi-file-earmark-pdf"));

    /**
     * Opciones propias (Taller 6): pantallas de libre acceso para cualquier usuario autenticado.
     * No dependen del perfil, se muestran siempre en la sección final «Opciones propias».
     */
    public static final Set<String> OPCIONES_PROPIAS = Set.of("S008");
    public static final String SECCION_PROPIAS = "PRO";

    private static final List<String> ORDEN_SISTEMAS = List.of("PER", "FIN", "SEG", "HOS", "REP");
    private static final List<String> ORDEN_GRUPOS = List.of("Adm. Tablas Básicas", "Procesos", "Reportes");

    private static int posicion(List<String> orden, String valor) {
        int i = valor == null ? -1 : orden.indexOf(valor);
        return i < 0 ? orden.size() : i;
    }

    private final OpcionRepository opcionRepository;

    public MenuServicio(OpcionRepository opcionRepository) {
        this.opcionRepository = opcionRepository;
    }

    /** Opciones permitidas agrupadas por sistema, en el orden del menú. */
    @Transactional(readOnly = true)
    public List<MenuSistema> menu(String codigoUsuario) {
        Map<String, MenuSistema> grupos = new LinkedHashMap<>();
        // Orden de la pizarra: Personal, Finanzas, Seguridad, Gestión Hospitalaria; dentro de cada uno
        // primero las tablas básicas, luego los procesos y al final los reportes.
        List<Opcion> permitidas = opcionRepository.findOpcionesPermitidas(codigoUsuario).stream()
                .sorted(Comparator.comparingInt((Opcion o) -> posicion(ORDEN_SISTEMAS, o.getSistema().getCodigoSistema()))
                        .thenComparingInt(o -> posicion(ORDEN_GRUPOS, o.getGrupo()))
                        .thenComparing(Opcion::getCodigoOpcion))
                .toList();
        for (Opcion opcion : permitidas) {
            if (opcion.getPadre() != null || opcion.getUrlOpcion() == null || opcion.getUrlOpcion().isBlank()) {
                continue; // las acciones CRUD no son pantallas: no van en el menú
            }
            if (OPCIONES_PROPIAS.contains(opcion.getCodigoOpcion())) {
                continue; // va en la sección «Opciones propias», no en la de su subsistema
            }
            String codigoSistema = opcion.getSistema().getCodigoSistema();
            MenuSistema grupo = grupos.computeIfAbsent(codigoSistema, c -> new MenuSistema(c,
                    opcion.getSistema().getDescripcionSistema(), ICONOS_SISTEMA.getOrDefault(c, "bi-grid")));
            grupo.getOpciones().add(new OpcionMenu(opcion.getCodigoOpcion(), opcion.getDescripcionOpcion(),
                    opcion.getUrlOpcion(), ICONOS_OPCION.getOrDefault(opcion.getCodigoOpcion(), "bi-box-arrow-in-right"),
                    opcion.getGrupo()));
        }
        // Sección OPCIONES PROPIAS: siempre visible para cualquier usuario autenticado.
        MenuSistema propias = new MenuSistema(SECCION_PROPIAS, "Opciones propias", "bi-person-gear");
        opcionRepository.findAllById(OPCIONES_PROPIAS).stream()
                .sorted(Comparator.comparing(Opcion::getCodigoOpcion))
                .forEach(o -> propias.getOpciones().add(new OpcionMenu(o.getCodigoOpcion(), o.getDescripcionOpcion(),
                        o.getUrlOpcion(), ICONOS_OPCION.getOrDefault(o.getCodigoOpcion(), "bi-person-gear"), "Mi cuenta")));
        grupos.put(SECCION_PROPIAS, propias);
        return List.copyOf(grupos.values());
    }

    /**
     * Opción que protege una ruta: la de URL más larga que sea prefijo de la ruta pedida.
     * Ej.: /seguridad/usuarios/api/admin está protegida por S001 (/seguridad/usuarios).
     */
    @Transactional(readOnly = true)
    public Optional<Opcion> opcionRequerida(String ruta) {
        return opcionRepository.findAll().stream()
                .filter(o -> !OPCIONES_PROPIAS.contains(o.getCodigoOpcion())) // acceso libre
                .filter(o -> o.getUrlOpcion() != null && !o.getUrlOpcion().isBlank())
                .filter(o -> ruta.equals(o.getUrlOpcion()) || ruta.startsWith(o.getUrlOpcion() + "/"))
                .max(Comparator.comparingInt(o -> o.getUrlOpcion().length()));
    }

    /**
     * Acción CRUD que exige una petición a la API de una pantalla: POST crear, GET leer,
     * PUT/PATCH actualizar y DELETE eliminar. Vacío si la pantalla no tiene acciones definidas.
     */
    @Transactional(readOnly = true)
    public Optional<Opcion> accionRequerida(Opcion pantalla, String metodo) {
        String letra = switch (metodo) {
            case "POST" -> "C";
            case "GET" -> "R";
            case "PUT", "PATCH" -> "U";
            case "DELETE" -> "D";
            default -> null;
        };
        if (letra == null) {
            return Optional.empty();
        }
        return opcionRepository.findByPadre(pantalla.getCodigoOpcion()).stream()
                .filter(h -> letra.equals(h.getAccion()))
                .findFirst();
    }

    @Transactional(readOnly = true)
    public boolean tieneOpcion(String codigoUsuario, String codigoOpcion) {
        return opcionRepository.findOpcionesPermitidas(codigoUsuario).stream()
                .anyMatch(o -> o.getCodigoOpcion().equals(codigoOpcion));
    }
}
