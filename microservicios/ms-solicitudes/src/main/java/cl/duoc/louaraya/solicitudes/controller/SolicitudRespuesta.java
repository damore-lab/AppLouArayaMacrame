package cl.duoc.louaraya.solicitudes.controller;

import cl.duoc.louaraya.solicitudes.model.Solicitud;

public record SolicitudRespuesta(Long id, long usuarioId, Integer productoId, String evento,
                                String medidas, String material, String colores, String fecha,
                                String observaciones, String estado, long creado) {
    static SolicitudRespuesta de(Solicitud s) {
        return new SolicitudRespuesta(s.getId(), s.getUsuarioId(), s.getProductoId(), s.getEvento(),
                s.getMedidas(), s.getMaterial(), s.getColores(), s.getFecha(), s.getObservaciones(),
                s.getEstado(), s.getCreado());
    }
}
