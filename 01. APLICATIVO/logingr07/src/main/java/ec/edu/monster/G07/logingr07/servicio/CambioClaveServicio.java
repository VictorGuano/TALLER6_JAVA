/*
 * SIGH - Hospital General Monster Salud
 * Taller final - Grupo GR07
 * Subsistema de Seguridad - Proceso «Cambiar clave» (S008)
 */
package ec.edu.monster.G07.logingr07.servicio;

import ec.edu.monster.G07.logingr07.dto.ReglaNegocioException;
import ec.edu.monster.G07.logingr07.modelo.Usuario;
import ec.edu.monster.G07.logingr07.repository.UsuarioRepository;
import ec.edu.monster.G07.logingr07.utils.SeguridadUtil;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * El usuario que inició sesión cambia su propia contraseña: debe escribir la actual, y la nueva
 * cumple la política del hospital (8 a 64 caracteres, letras y números) y es distinta a la anterior.
 * Se guarda solo el hash SHA-256 y el cambio queda en la auditoría.
 */
@Service
public class CambioClaveServicio {

    private final UsuarioRepository usuarioRepository;
    private final AuditoriaServicio auditoria;

    public CambioClaveServicio(UsuarioRepository usuarioRepository, AuditoriaServicio auditoria) {
        this.usuarioRepository = usuarioRepository;
        this.auditoria = auditoria;
    }

    @Transactional
    public void cambiar(String codigoUsuario, String actual, String nueva, String confirmacion, String ip) {
        Usuario usuario = usuarioRepository.findById(codigoUsuario)
                .orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
        if (actual == null || actual.isEmpty() || !SeguridadUtil.coincide(actual, usuario.getPassword())) {
            auditoria.registrar(codigoUsuario, "CAMBIAR CONTRASEÑA", "FALLIDO", "La contraseña actual no es correcta", ip);
            throw new ReglaNegocioException("La contraseña actual no es correcta.");
        }
        if (nueva == null || !nueva.equals(confirmacion)) {
            throw new ReglaNegocioException("La nueva contraseña y su confirmación no coinciden.");
        }
        String error = SeguridadUtil.validarPolitica(nueva);
        if (error != null) {
            throw new ReglaNegocioException(error);
        }
        if (SeguridadUtil.coincide(nueva, usuario.getPassword())) {
            throw new ReglaNegocioException("La nueva contraseña debe ser diferente a la actual.");
        }
        usuario.setPassword(SeguridadUtil.sha256(nueva));
        usuario.setFechaModificacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
        auditoria.registrar(codigoUsuario, "CAMBIAR CONTRASEÑA", "EXITOSO", "El usuario cambió su contraseña", ip);
    }
}
