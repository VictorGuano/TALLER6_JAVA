/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Subsistema de Personal
 */
package ec.edu.monster.G07.logingr07.servicio;

import ec.edu.monster.G07.logingr07.dto.ReglaNegocioException;
import ec.edu.monster.G07.logingr07.modelo.Empleado;
import ec.edu.monster.G07.logingr07.modelo.FotoEmpleado;
import ec.edu.monster.G07.logingr07.repository.EmpleadoRepository;
import ec.edu.monster.G07.logingr07.repository.FotoEmpleadoRepository;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** Subir, consultar y quitar la foto del empleado. Solo acepta JPG, PNG o WEBP de hasta 2 MB. */
@Service
public class FotoEmpleadoServicio {

    private static final String MODULO = "PERSONAL";
    public static final long TAMANO_MAXIMO = 2L * 1024 * 1024;

    private final FotoEmpleadoRepository fotoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final AuditoriaServicio auditoria;

    public FotoEmpleadoServicio(FotoEmpleadoRepository fotoRepository, EmpleadoRepository empleadoRepository,
            AuditoriaServicio auditoria) {
        this.fotoRepository = fotoRepository;
        this.empleadoRepository = empleadoRepository;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public Optional<FotoEmpleado> buscar(String codigoEmpleado) {
        return fotoRepository.findById(codigoEmpleado).map(f -> {
            f.getImagen(); // fuerza la carga dentro de la transacción
            return f;
        });
    }

    @Transactional
    public void guardar(String codigoEmpleado, MultipartFile archivo, String actor, String ip) {
        Empleado e = empleadoRepository.findById(codigoEmpleado)
                .orElseThrow(() -> new ReglaNegocioException("No existe el empleado " + codigoEmpleado + "."));
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Seleccione una imagen para la foto del empleado.");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ReglaNegocioException("La foto no puede superar 2 MB.");
        }
        byte[] bytes;
        try {
            bytes = archivo.getBytes();
        } catch (IOException ex) {
            throw new ReglaNegocioException("No se pudo leer la imagen seleccionada.");
        }
        String tipo = tipoReal(bytes);
        if (tipo == null) {
            throw new ReglaNegocioException("Formato no permitido. Use una imagen JPG, PNG o WEBP.");
        }
        FotoEmpleado f = fotoRepository.findById(codigoEmpleado).orElseGet(FotoEmpleado::new);
        f.setCodigoEmpleado(codigoEmpleado);
        f.setImagen(bytes);
        f.setTipo(tipo);
        f.setFecha(LocalDateTime.now());
        fotoRepository.save(f);
        auditoria.registrar(MODULO, actor, "SUBIR FOTO EMPLEADO", "EXITOSO",
                "Se cargó la foto del empleado " + e.getCodigoEmpleado() + " - " + e.getApellidos() + " "
                        + e.getNombres() + " (" + tipo + ", " + (bytes.length / 1024) + " KB)", ip);
    }

    @Transactional
    public void quitar(String codigoEmpleado, String actor, String ip) {
        if (!fotoRepository.existsById(codigoEmpleado)) {
            return;
        }
        fotoRepository.deleteById(codigoEmpleado);
        auditoria.registrar(MODULO, actor, "QUITAR FOTO EMPLEADO", "EXITOSO",
                "Se quitó la foto del empleado " + codigoEmpleado, ip);
    }

    /** Revisa los primeros bytes del archivo (no se confía en la extensión ni en el tipo que envía el navegador). */
    private static String tipoReal(byte[] b) {
        if (b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "image/png";
        }
        if (b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}
