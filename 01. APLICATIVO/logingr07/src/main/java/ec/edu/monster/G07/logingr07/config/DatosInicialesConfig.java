/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Datos iniciales del sistema
 */
package ec.edu.monster.G07.logingr07.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Carga los datos base del SIGH al arrancar. Las tablas las crea Hibernate
 * (spring.jpa.hibernate.ddl-auto=update) a partir de las entidades, así que el proyecto
 * funciona sin ejecutar ningún script .sql: basta con que MariaDB/MySQL esté encendido.
 *
 * Todas las sentencias usan INSERT IGNORE: si el registro ya existe no se toca, por lo que
 * se puede ejecutar en cada arranque sin duplicar ni sobrescribir datos.
 * Contraseña de los usuarios de prueba: Monster2026 (SHA-256).
 */
@Configuration
public class DatosInicialesConfig {

    private static final Logger LOG = LoggerFactory.getLogger(DatosInicialesConfig.class);

    private static final String HASH_MONSTER2026 = "eae5f19894f1c02d982e2df6434b2dcbf4844a6afa52b96bd2fac1dc6c6ede38";

    @Bean
    @Order(1)
    CommandLineRunner cargarDatosIniciales(JdbcTemplate jdbc) {
        return args -> {
            int total = 0;

            // ---------- Catálogos ----------
            total += jdbc.update("""
                    INSERT IGNORE INTO XEEST_ESTAD (XEEST_CODIGO, XEEST_DESCRI) VALUES
                     ('A', 'ACTIVO'), ('I', 'INACTIVO'), ('B', 'BLOQUEADO')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO PEGEN_GENER (PEGEN_CODIGO, PEGEN_DESCRI) VALUES
                     ('M', 'Masculino'), ('F', 'Femenino')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO PEESC_ESTCI (PEESC_CODIGO, PEESC_DESCRI) VALUES
                     ('S', 'Soltero/a'), ('C', 'Casado/a'), ('D', 'Divorciado/a'), ('V', 'Viudo/a'), ('U', 'Unión de hecho')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO PETSA_TIPSA (PETSA_CODIGO, PETSA_DESCRI) VALUES
                     ('A+', 'A+'), ('A-', 'A-'), ('B+', 'B+'), ('B-', 'B-'),
                     ('AB+', 'AB+'), ('AB-', 'AB-'), ('O+', 'O+'), ('O-', 'O-')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO PENIV_NIVEL (PENIV_CODIGO, PENIV_DESCRI) VALUES
                     ('1', 'Bachillerato'), ('2', 'Técnico / Tecnológico'), ('3', 'Tercer nivel'), ('4', 'Cuarto nivel')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO PEPAR_PAREN (PEPAR_CODIGO, PEPAR_DESCRI) VALUES
                     ('P', 'Padre'), ('M', 'Madre'), ('C', 'Cónyuge'), ('H', 'Hijo/a'), ('E', 'Hermano/a'), ('O', 'Otro')
                    """);

            // ---------- Departamentos y cargos (listbox del Taller 1) ----------
            total += jdbc.update("""
                    INSERT IGNORE INTO PEDEP_DEPAR (PEDEP_CODIGO, PEDEP_DESCRI) VALUES
                     ('ADM', 'Administración'), ('CEX', 'Consulta externa'), ('EME', 'Emergencia'),
                     ('HOS', 'Hospitalización'), ('LAB', 'Laboratorio'), ('IMA', 'Imagenología'),
                     ('FAR', 'Farmacia'), ('QUI', 'Quirófano'), ('FAC', 'Facturación')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO PECAR_CARGO (PEDEP_CODIGO, PECAR_CODIGO, PECAR_DESCRI) VALUES
                     ('ADM', 'ADS', 'Administrador de sistemas'), ('CEX', 'MED', 'Médico'),
                     ('HOS', 'ENF', 'Enfermero/a'), ('FAR', 'FAR', 'Farmacéutico/a')
                    """);

            // ---------- Empleados ----------
            total += jdbc.update("""
                    INSERT IGNORE INTO PEEMP_EMPLE (PEEMP_CODIGO, PEGEN_CODIGO, PEESC_CODIGO, PEDEP_CODIGO, PECAR_CODIGO,
                     PEEMP_CEDULA, PEEMP_APELLI, PEEMP_NOMBRE, PEEMP_FECNAC, PEEMP_EMAIL, PEEMP_TELEFO, PEEMP_DIRECC,
                     PEEMP_REGPRO, PEEMP_ESTADO) VALUES
                     ('EMP0000001', 'M', 'C', 'ADM', 'ADS', '1712345678', 'PEREZ LOPEZ', 'JUAN CARLOS', '1988-04-12',
                      'jperez@monstersalud.ec', '0991234567', 'Av. Amazonas N24-15, Quito', NULL, 'A'),
                     ('EMP0000002', 'F', 'S', 'CEX', 'MED', '1723456789', 'TORRES VACA', 'MARIA JOSE', '1990-09-03',
                      'mtorres@monstersalud.ec', '0987654321', 'Calle Rio Coca E5-20, Quito', 'MSP-17-04521', 'A'),
                     ('EMP0000003', 'F', 'C', 'HOS', 'ENF', '1734567890', 'GUERRERO PAZ', 'ANA LUCIA', '1993-01-25',
                      'aguerrero@monstersalud.ec', '0976543210', 'Av. 6 de Diciembre, Quito', 'MSP-17-08830', 'A'),
                     ('EMP0000004', 'M', 'S', 'FAR', 'FAR', '1745678901', 'ANDRADE SALAZAR', 'LUIS FERNANDO', '1985-11-30',
                      'landrade@monstersalud.ec', '0965432109', 'Sangolqui, Pichincha', 'MSP-17-01177', 'A'),
                     ('EMP0000005', 'F', 'S', 'CEX', 'MED', '1756789012', 'CARDENAS RUIZ', 'PAOLA ANDREA', '1991-06-18',
                      'pcardenas@monstersalud.ec', '0954321098', 'Cumbaya, Quito', 'MSP-17-09912', 'A'),
                     ('EMP0000006', 'M', 'C', 'HOS', 'ENF', '1767890123', 'MOLINA ORTIZ', 'DIEGO ARMANDO', '1994-02-07',
                      'dmolina@monstersalud.ec', '0943210987', 'Conocoto, Quito', 'MSP-17-11204', 'A')
                    """);

            // ---------- Seguridad: perfiles, usuarios, sistemas, opciones y permisos ----------
            total += jdbc.update("""
                    INSERT IGNORE INTO XEPER_PERFI (XEPER_CODIGO, XEPER_DESCRI, XEPER_OBSERV) VALUES
                     ('ADM', 'ADMINISTRADOR DEL SISTEMA', 'Gestiona usuarios, perfiles, opciones y auditoría'),
                     ('MED', 'MEDICO', 'Atiende consultas, emite recetas y ordena exámenes'),
                     ('ENF', 'ENFERMERO', 'Registra signos vitales y apoya la atención'),
                     ('FAR', 'FARMACEUTICO', 'Dispensa recetas y controla inventario')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO XEUSU_USUAR (XEUSU_CODIGO, PEEMP_CODIGO, XEEST_CODIGO, XEUSU_PASSWO, XEUSU_INTFAL,
                     XEUSU_FECCRE, XEUSU_FECMOD, XEUSU_ULTACC, XEUSU_PIEFIR) VALUES
                     ('admin', 'EMP0000001', 'A', ?, 0, NOW(), NULL, NULL, 'Administrador del SIGH'),
                     ('mtorres', 'EMP0000002', 'A', ?, 0, NOW(), NULL, NULL, 'Dra. María José Torres - Medicina General'),
                     ('aguerrero', 'EMP0000003', 'A', ?, 0, NOW(), NULL, NULL, 'Lcda. Ana Guerrero - Enfermería'),
                     ('landrade', 'EMP0000004', 'A', ?, 0, NOW(), NULL, NULL, 'Q.F. Luis Andrade - Farmacia'),
                     ('pcardenas', 'EMP0000005', 'A', ?, 0, NOW(), NULL, NULL, 'Dra. Paola Cárdenas - Consulta externa'),
                     ('dmolina', 'EMP0000006', 'A', ?, 0, NOW(), NULL, NULL, 'Lcdo. Diego Molina - Hospitalización')
                    """, HASH_MONSTER2026, HASH_MONSTER2026, HASH_MONSTER2026, HASH_MONSTER2026,
                    HASH_MONSTER2026, HASH_MONSTER2026);
            total += jdbc.update("""
                    INSERT IGNORE INTO XEUXP_USUPE (XEUSU_CODIGO, XEPER_CODIGO, XEUXP_FECASI, XEUXP_FECRET) VALUES
                     ('admin', 'ADM', NOW(), NULL), ('mtorres', 'MED', NOW(), NULL),
                     ('aguerrero', 'ENF', NOW(), NULL), ('landrade', 'FAR', NOW(), NULL)
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO XESIS_SISTE (XESIS_CODIGO, XESIS_DESCRI) VALUES
                     ('SEG', 'SEGURIDAD'), ('PER', 'PERSONAL'), ('REP', 'REPORTES')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOPC_OPCIO (XEOPC_CODIGO, XESIS_CODIGO, XEOPC_DESCRI, XEOPC_URL) VALUES
                     ('S001', 'SEG', 'Administrar usuarios', '/seguridad/usuarios'),
                     ('S002', 'SEG', 'Administrar perfiles', '/seguridad/perfiles'),
                     ('S003', 'SEG', 'Consultar auditoría', '/seguridad/auditoria'),
                     ('S004', 'SEG', 'Asignar usuarios a perfil', '/seguridad/asignacion'),
                     ('P001', 'PER', 'Administrar departamentos', '/personal/departamentos'),
                     ('P002', 'PER', 'Administrar cargos', '/personal/cargos'),
                     ('P003', 'PER', 'Mantenimiento de empleados', '/personal/empleados'),
                     ('R001', 'REP', 'Reportes de personal', '/reportes')
                    """);
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOXP_OPCPE (XEPER_CODIGO, XEOPC_CODIGO, XEOXP_FECASI, XEOXP_FECRET) VALUES
                     ('ADM', 'S001', NOW(), NULL), ('ADM', 'S002', NOW(), NULL), ('ADM', 'S003', NOW(), NULL),
                     ('ADM', 'P001', NOW(), NULL), ('ADM', 'P002', NOW(), NULL), ('ADM', 'P003', NOW(), NULL),
                     ('ADM', 'R001', NOW(), NULL), ('ADM', 'S004', NOW(), NULL)
                    """);

            // ---------- Taller final: permisos jerárquicos (subsistema -> grupo -> opción -> CRUD) ----------
            // Subsistemas de la pizarra: Personal, Finanzas, Seguridad y Gestión hospitalaria.
            total += jdbc.update("""
                    INSERT IGNORE INTO XESIS_SISTE (XESIS_CODIGO, XESIS_DESCRI) VALUES
                     ('FIN', 'FINANZAS'), ('HOS', 'GESTIÓN HOSPITALARIA')
                    """);
            // Pantallas (con URL). Las que aún no existen abren en-construccion.jsp (EnConstruccionControlador).
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOPC_OPCIO (XEOPC_CODIGO, XESIS_CODIGO, XEOPC_DESCRI, XEOPC_URL, XEOPC_GRUPO) VALUES
                     ('P004', 'PER', 'Rol de pagos', '/personal/rol-pago', 'Procesos'),
                     ('P005', 'PER', 'Emitir factura', '/personal/factura', 'Procesos'),
                     ('P006', 'PER', 'Tipo de personal', '/personal/tipo-personal', 'Adm. Tablas Básicas'),
                     ('F001', 'FIN', 'Bancos', '/finanzas/bancos', 'Adm. Tablas Básicas'),
                     ('F002', 'FIN', 'Tipos de cuenta', '/finanzas/tipo-cuentas', 'Adm. Tablas Básicas'),
                     ('F003', 'FIN', 'Productos', '/finanzas/productos', 'Adm. Tablas Básicas'),
                     ('F004', 'FIN', 'Reportes financieros', '/finanzas/reportes', 'Reportes'),
                     ('S005', 'SEG', 'Sistemas', '/seguridad/sistemas', 'Adm. Tablas Básicas'),
                     ('S006', 'SEG', 'Perfiles', '/seguridad/perfiles-tabla', 'Adm. Tablas Básicas'),
                     ('S007', 'SEG', 'Opciones', '/seguridad/opciones', 'Adm. Tablas Básicas'),
                     ('S008', 'SEG', 'Cambiar contraseña', '/seguridad/cambiar-clave', 'Procesos'),
                     ('H001', 'HOS', 'Hospitales', '/hospital/hospitales', 'Adm. Tablas Básicas'),
                     ('H002', 'HOS', 'Especialidades', '/hospital/especialidades', 'Adm. Tablas Básicas'),
                     ('H003', 'HOS', 'Reportes hospitalarios', '/hospital/reportes', 'Reportes')
                    """);
            // Opciones que ya existían: se ubican en su grupo (y la entrega anterior usaba otros nombres).
            jdbc.update("UPDATE XEOPC_OPCIO SET XEOPC_GRUPO = 'Adm. Tablas Básicas' WHERE XEOPC_CODIGO IN ('P001','P002','P003','S001') AND (XEOPC_GRUPO IS NULL OR XEOPC_GRUPO IN ('Administración','Seguridad'))");
            jdbc.update("UPDATE XEOPC_OPCIO SET XEOPC_GRUPO = 'Adm. Tablas Básicas' WHERE XEOPC_PADRE IS NOT NULL AND XEOPC_GRUPO = 'Administración'");
            jdbc.update("UPDATE XEOPC_OPCIO SET XEOPC_GRUPO = 'Procesos' WHERE XEOPC_CODIGO IN ('S002','S004') AND (XEOPC_GRUPO IS NULL OR XEOPC_GRUPO = 'Seguridad')");
            jdbc.update("UPDATE XEOPC_OPCIO SET XEOPC_GRUPO = 'Reportes' WHERE XEOPC_CODIGO = 'S003' AND (XEOPC_GRUPO IS NULL OR XEOPC_GRUPO = 'Seguridad')");
            // «Reportes de personal» pasa del sistema REPORTES al subsistema PERSONAL.
            jdbc.update("UPDATE XEOPC_OPCIO SET XEOPC_GRUPO = 'Reportes', XESIS_CODIGO = 'PER' WHERE XEOPC_CODIGO = 'R001' AND XESIS_CODIGO = 'REP'");
            jdbc.update("UPDATE XEOPC_OPCIO SET XEOPC_DESCRI = 'Emitir factura' WHERE XEOPC_CODIGO = 'P005' AND XEOPC_DESCRI = 'Factura'");
            // Acciones CRUD de cada tabla básica (sin URL: no aparecen en el menú).
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOPC_OPCIO (XEOPC_CODIGO, XESIS_CODIGO, XEOPC_DESCRI, XEOPC_URL, XEOPC_PADRE, XEOPC_GRUPO, XEOPC_ACCION) VALUES
                     ('P01C', 'PER', 'Departamentos: crear', NULL, 'P001', 'Adm. Tablas Básicas', 'C'),
                     ('P01R', 'PER', 'Departamentos: leer', NULL, 'P001', 'Adm. Tablas Básicas', 'R'),
                     ('P01U', 'PER', 'Departamentos: actualizar', NULL, 'P001', 'Adm. Tablas Básicas', 'U'),
                     ('P01D', 'PER', 'Departamentos: eliminar', NULL, 'P001', 'Adm. Tablas Básicas', 'D'),
                     ('P02C', 'PER', 'Cargos: crear', NULL, 'P002', 'Adm. Tablas Básicas', 'C'),
                     ('P02R', 'PER', 'Cargos: leer', NULL, 'P002', 'Adm. Tablas Básicas', 'R'),
                     ('P02U', 'PER', 'Cargos: actualizar', NULL, 'P002', 'Adm. Tablas Básicas', 'U'),
                     ('P02D', 'PER', 'Cargos: eliminar', NULL, 'P002', 'Adm. Tablas Básicas', 'D'),
                     ('P03C', 'PER', 'Empleados: crear', NULL, 'P003', 'Adm. Tablas Básicas', 'C'),
                     ('P03R', 'PER', 'Empleados: leer', NULL, 'P003', 'Adm. Tablas Básicas', 'R'),
                     ('P03U', 'PER', 'Empleados: actualizar', NULL, 'P003', 'Adm. Tablas Básicas', 'U'),
                     ('P03D', 'PER', 'Empleados: eliminar', NULL, 'P003', 'Adm. Tablas Básicas', 'D'),
                     ('P06C', 'PER', 'Tipo de personal: crear', NULL, 'P006', 'Adm. Tablas Básicas', 'C'),
                     ('P06R', 'PER', 'Tipo de personal: leer', NULL, 'P006', 'Adm. Tablas Básicas', 'R'),
                     ('P06U', 'PER', 'Tipo de personal: actualizar', NULL, 'P006', 'Adm. Tablas Básicas', 'U'),
                     ('P06D', 'PER', 'Tipo de personal: eliminar', NULL, 'P006', 'Adm. Tablas Básicas', 'D'),
                     ('F01C', 'FIN', 'Bancos: crear', NULL, 'F001', 'Adm. Tablas Básicas', 'C'),
                     ('F01R', 'FIN', 'Bancos: leer', NULL, 'F001', 'Adm. Tablas Básicas', 'R'),
                     ('F01U', 'FIN', 'Bancos: actualizar', NULL, 'F001', 'Adm. Tablas Básicas', 'U'),
                     ('F01D', 'FIN', 'Bancos: eliminar', NULL, 'F001', 'Adm. Tablas Básicas', 'D'),
                     ('F02C', 'FIN', 'Tipos de cuenta: crear', NULL, 'F002', 'Adm. Tablas Básicas', 'C'),
                     ('F02R', 'FIN', 'Tipos de cuenta: leer', NULL, 'F002', 'Adm. Tablas Básicas', 'R'),
                     ('F02U', 'FIN', 'Tipos de cuenta: actualizar', NULL, 'F002', 'Adm. Tablas Básicas', 'U'),
                     ('F02D', 'FIN', 'Tipos de cuenta: eliminar', NULL, 'F002', 'Adm. Tablas Básicas', 'D'),
                     ('F03C', 'FIN', 'Productos: crear', NULL, 'F003', 'Adm. Tablas Básicas', 'C'),
                     ('F03R', 'FIN', 'Productos: leer', NULL, 'F003', 'Adm. Tablas Básicas', 'R'),
                     ('F03U', 'FIN', 'Productos: actualizar', NULL, 'F003', 'Adm. Tablas Básicas', 'U'),
                     ('F03D', 'FIN', 'Productos: eliminar', NULL, 'F003', 'Adm. Tablas Básicas', 'D'),
                     ('S01C', 'SEG', 'Usuarios: crear', NULL, 'S001', 'Adm. Tablas Básicas', 'C'),
                     ('S01R', 'SEG', 'Usuarios: leer', NULL, 'S001', 'Adm. Tablas Básicas', 'R'),
                     ('S01U', 'SEG', 'Usuarios: actualizar', NULL, 'S001', 'Adm. Tablas Básicas', 'U'),
                     ('S01D', 'SEG', 'Usuarios: eliminar', NULL, 'S001', 'Adm. Tablas Básicas', 'D'),
                     ('S05C', 'SEG', 'Sistemas: crear', NULL, 'S005', 'Adm. Tablas Básicas', 'C'),
                     ('S05R', 'SEG', 'Sistemas: leer', NULL, 'S005', 'Adm. Tablas Básicas', 'R'),
                     ('S05U', 'SEG', 'Sistemas: actualizar', NULL, 'S005', 'Adm. Tablas Básicas', 'U'),
                     ('S05D', 'SEG', 'Sistemas: eliminar', NULL, 'S005', 'Adm. Tablas Básicas', 'D'),
                     ('S06C', 'SEG', 'Perfiles: crear', NULL, 'S006', 'Adm. Tablas Básicas', 'C'),
                     ('S06R', 'SEG', 'Perfiles: leer', NULL, 'S006', 'Adm. Tablas Básicas', 'R'),
                     ('S06U', 'SEG', 'Perfiles: actualizar', NULL, 'S006', 'Adm. Tablas Básicas', 'U'),
                     ('S06D', 'SEG', 'Perfiles: eliminar', NULL, 'S006', 'Adm. Tablas Básicas', 'D'),
                     ('S07C', 'SEG', 'Opciones: crear', NULL, 'S007', 'Adm. Tablas Básicas', 'C'),
                     ('S07R', 'SEG', 'Opciones: leer', NULL, 'S007', 'Adm. Tablas Básicas', 'R'),
                     ('S07U', 'SEG', 'Opciones: actualizar', NULL, 'S007', 'Adm. Tablas Básicas', 'U'),
                     ('S07D', 'SEG', 'Opciones: eliminar', NULL, 'S007', 'Adm. Tablas Básicas', 'D'),
                     ('H01C', 'HOS', 'Hospitales: crear', NULL, 'H001', 'Adm. Tablas Básicas', 'C'),
                     ('H01R', 'HOS', 'Hospitales: leer', NULL, 'H001', 'Adm. Tablas Básicas', 'R'),
                     ('H01U', 'HOS', 'Hospitales: actualizar', NULL, 'H001', 'Adm. Tablas Básicas', 'U'),
                     ('H01D', 'HOS', 'Hospitales: eliminar', NULL, 'H001', 'Adm. Tablas Básicas', 'D'),
                     ('H02C', 'HOS', 'Especialidades: crear', NULL, 'H002', 'Adm. Tablas Básicas', 'C'),
                     ('H02R', 'HOS', 'Especialidades: leer', NULL, 'H002', 'Adm. Tablas Básicas', 'R'),
                     ('H02U', 'HOS', 'Especialidades: actualizar', NULL, 'H002', 'Adm. Tablas Básicas', 'U'),
                     ('H02D', 'HOS', 'Especialidades: eliminar', NULL, 'H002', 'Adm. Tablas Básicas', 'D')
                    """);
            // El Administrador recibe todas las pantallas nuevas.
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOXP_OPCPE (XEPER_CODIGO, XEOPC_CODIGO, XEOXP_FECASI, XEOXP_FECRET)
                    SELECT 'ADM', XEOPC_CODIGO, NOW(), NULL FROM XEOPC_OPCIO
                     WHERE XEOPC_PADRE IS NULL AND XEOPC_CODIGO IN ('P004','P005','P006','F001','F002','F003','F004',
                           'S005','S006','S007','S008','H001','H002','H003')
                    """);
            // Cambiar contraseña: todos los perfiles la reciben una vez (luego se puede retirar en el panel).
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOXP_OPCPE (XEPER_CODIGO, XEOPC_CODIGO, XEOXP_FECASI, XEOXP_FECRET)
                    SELECT XEPER_CODIGO, 'S008', NOW(), NULL FROM XEPER_PERFI
                    """);
            // Perfiles que ya tenían una pantalla con CRUD pero aún no sus acciones: reciben las cuatro,
            // así nadie pierde acceso al actualizar. Solo ocurre la primera vez (después ya hay filas).
            total += jdbc.update("""
                    INSERT IGNORE INTO XEOXP_OPCPE (XEPER_CODIGO, XEOPC_CODIGO, XEOXP_FECASI, XEOXP_FECRET)
                    SELECT op.XEPER_CODIGO, h.XEOPC_CODIGO, NOW(), NULL
                      FROM XEOXP_OPCPE op
                      JOIN XEOPC_OPCIO h ON h.XEOPC_PADRE = op.XEOPC_CODIGO
                     WHERE op.XEOXP_FECRET IS NULL
                       AND NOT EXISTS (SELECT 1 FROM (SELECT x.XEPER_CODIGO, hh.XEOPC_PADRE
                                                        FROM XEOXP_OPCPE x
                                                        JOIN XEOPC_OPCIO hh ON hh.XEOPC_CODIGO = x.XEOPC_CODIGO
                                                       WHERE hh.XEOPC_PADRE IS NOT NULL) ya
                                        WHERE ya.XEPER_CODIGO = op.XEPER_CODIGO AND ya.XEOPC_PADRE = op.XEOPC_CODIGO)
                    """);

            if (total > 0) {
                LOG.info("[SIGH] Datos iniciales cargados: {} registros nuevos", total);
            } else {
                LOG.info("[SIGH] Datos iniciales ya presentes, no se agregó nada");
            }
        };
    }
}
