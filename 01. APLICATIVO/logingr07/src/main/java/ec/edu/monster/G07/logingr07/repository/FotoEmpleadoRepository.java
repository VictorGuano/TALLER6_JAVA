/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Subsistema de Personal
 */
package ec.edu.monster.G07.logingr07.repository;

import ec.edu.monster.G07.logingr07.modelo.FotoEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio JPA de la foto del empleado (clave = código de empleado). */
public interface FotoEmpleadoRepository extends JpaRepository<FotoEmpleado, String> {
}
