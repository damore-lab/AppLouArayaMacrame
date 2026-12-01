package cl.duoc.louaraya.solicitudes.controller;

import cl.duoc.louaraya.solicitudes.model.Solicitud;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record AltaSolicitud(Integer productoId, @NotBlank String evento, @NotBlank String medidas,
                     @NotBlank String material, @NotBlank String colores, @NotBlank String fecha,
                     @Size(max = 800) String observaciones) {
    Solicitud aSolicitud() {
        Solicitud solicitud = new Solicitud();
        solicitud.setProductoId(productoId);
        solicitud.setEvento(evento);
        solicitud.setMedidas(medidas);
        solicitud.setMaterial(material);
        solicitud.setColores(colores);
        solicitud.setFecha(fecha);
        solicitud.setObservaciones(observaciones);
        return solicitud;
    }
}
