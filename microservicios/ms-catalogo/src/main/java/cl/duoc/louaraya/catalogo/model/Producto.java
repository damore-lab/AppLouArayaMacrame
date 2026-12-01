package cl.duoc.louaraya.catalogo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Producto de macramé. Los nombres de los campos coinciden con los de la app Android. */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 600)
    @Column(length = 600)
    private String descripcion;

    @NotBlank(message = "La categoría es obligatoria")
    private String categoria;

    @NotBlank(message = "El material es obligatorio")
    private String material;

    @NotBlank(message = "Las dimensiones son obligatorias")
    private String dimensiones;

    @Min(value = 1, message = "El precio debe ser mayor que cero")
    private int precio;

    private boolean disponible = true;

    @Column(length = 500)
    private String imagenUri;

    public Producto() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public String getDimensiones() { return dimensiones; }
    public void setDimensiones(String dimensiones) { this.dimensiones = dimensiones; }
    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getImagenUri() {
        String clave = claveImagen();
        return clave == null ? null : "/api/productos/" + id + "/imagen?v=" + clave;
    }

    public String claveImagen() {
        return imagenUri != null && imagenUri.matches("[0-9a-f-]{36}\\.jpg") ? imagenUri : null;
    }

    public void asignarImagen(String clave) { imagenUri = clave; }
}
