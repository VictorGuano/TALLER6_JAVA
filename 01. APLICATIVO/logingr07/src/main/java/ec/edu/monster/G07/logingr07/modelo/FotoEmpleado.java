/*
 * SIGH - Hospital General Monster Salud
 * Talleres Login y CRUD MVC en Java - Grupo GR07
 * Subsistema de Personal
 */
package ec.edu.monster.G07.logingr07.modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Fotografía de un empleado (tabla PEFOT_FOTO). Va en una tabla aparte para que el listado de
 * empleados no cargue las imágenes; hay como máximo una foto por empleado.
 */
@Entity
@Table(name = "PEFOT_FOTO")
public class FotoEmpleado implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "PEEMP_CODIGO", length = 10)
    private String codigoEmpleado;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "PEFOT_IMAGEN", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] imagen;

    @Column(name = "PEFOT_TIPO", length = 20, nullable = false)
    private String tipo;

    @Column(name = "PEFOT_FECHA", nullable = false)
    private LocalDateTime fecha;

    public String getCodigoEmpleado() { return codigoEmpleado; }
    public void setCodigoEmpleado(String codigoEmpleado) { this.codigoEmpleado = codigoEmpleado; }
    public byte[] getImagen() { return imagen; }
    public void setImagen(byte[] imagen) { this.imagen = imagen; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
