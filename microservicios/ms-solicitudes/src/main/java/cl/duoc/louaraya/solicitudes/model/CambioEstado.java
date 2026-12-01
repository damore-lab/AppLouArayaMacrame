package cl.duoc.louaraya.solicitudes.model;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de PATCH /api/solicitudes/{id}/estado */
public class CambioEstado {

    @NotBlank(message = "El estado es obligatorio")
    private String estado;

    public CambioEstado() {
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
