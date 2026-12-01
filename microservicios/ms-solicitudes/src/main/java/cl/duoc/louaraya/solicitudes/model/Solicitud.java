package cl.duoc.louaraya.solicitudes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Cotización pedida por un cliente. Los campos coinciden con SolicitudEntity de la app. */
@Entity
@Table(name = "solicitudes")
public class Solicitud {

    public static final String PENDIENTE = "Pendiente";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(value = 1, message = "El usuario es obligatorio")
    private long usuarioId;

    private Integer productoId;

    @NotBlank(message = "El evento es obligatorio")
    private String evento;

    @NotBlank(message = "Las medidas son obligatorias")
    private String medidas;

    @NotBlank(message = "El material es obligatorio")
    private String material;

    @NotBlank(message = "Los colores son obligatorios")
    private String colores;

    @NotBlank(message = "La fecha es obligatoria")
    private String fecha;

    @Column(length = 800)
    private String observaciones = "";

    private String estado = PENDIENTE;

    private long creado;

    public Solicitud() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(long usuarioId) { this.usuarioId = usuarioId; }
    public Integer getProductoId() { return productoId; }
    public void setProductoId(Integer productoId) { this.productoId = productoId; }
    public String getEvento() { return evento; }
    public void setEvento(String evento) { this.evento = evento; }
    public String getMedidas() { return medidas; }
    public void setMedidas(String medidas) { this.medidas = medidas; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getColores() { return colores; }
    public void setColores(String colores) { this.colores = colores; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public long getCreado() { return creado; }
    public void setCreado(long creado) { this.creado = creado; }
}
