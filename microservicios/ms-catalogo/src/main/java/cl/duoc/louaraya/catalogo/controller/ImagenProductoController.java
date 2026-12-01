package cl.duoc.louaraya.catalogo.controller;

import cl.duoc.louaraya.catalogo.model.Producto;
import cl.duoc.louaraya.catalogo.service.ProductoService;
import java.io.IOException;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/productos/{id}/imagen")
class ImagenProductoController {
    private final ProductoService productos;

    ImagenProductoController(ProductoService productos) {
        this.productos = productos;
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Producto guardar(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) throws IOException {
        return productos.guardarImagen(id, archivo);
    }

    @GetMapping(produces = MediaType.IMAGE_JPEG_VALUE)
    ResponseEntity<byte[]> obtener(@PathVariable Long id, @RequestParam(required = false) String v)
            throws IOException {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(v == null ? CacheControl.noCache() : CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                .body(productos.leerImagen(id, v));
    }
}
