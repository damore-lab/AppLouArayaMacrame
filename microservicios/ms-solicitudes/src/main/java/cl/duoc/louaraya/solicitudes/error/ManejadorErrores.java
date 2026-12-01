package cl.duoc.louaraya.solicitudes.error;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte los errores en respuestas JSON claras (404 y 400). */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(RecursoNoEncontradoException e) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpo);
    }

    @ExceptionHandler(EstadoInvalidoException.class)
    public ResponseEntity<Map<String, String>> estadoInvalido(EstadoInvalidoException e) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", e.getMessage());
        return ResponseEntity.badRequest().body(cuerpo);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalido(MethodArgumentNotValidException e) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> cuerpo.put(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(cuerpo);
    }
}
