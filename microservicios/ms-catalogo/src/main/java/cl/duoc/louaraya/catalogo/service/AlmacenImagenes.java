package cl.duoc.louaraya.catalogo.service;

import cl.duoc.louaraya.catalogo.error.RecursoNoEncontradoException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AlmacenImagenes {
    private static final Logger LOG = LoggerFactory.getLogger(AlmacenImagenes.class);
    private final Path directorio;

    AlmacenImagenes(@Value("${catalogo.imagenes.directorio}") Path directorio) {
        this.directorio = directorio;
    }

    String reemplazar(MultipartFile archivo, String anterior) throws IOException {
        if (archivo.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "La foto supera 5 MiB");
        }
        if (!esJpegValido(archivo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una foto JPEG válida de hasta 4096 × 4096");
        }

        Files.createDirectories(directorio);
        String clave = UUID.randomUUID() + ".jpg";
        Path destino = Files.createFile(directorio.resolve(clave));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int estado) {
                if (estado == STATUS_COMMITTED) borrar(anterior);
                if (estado == STATUS_ROLLED_BACK) borrar(clave);
            }
        });
        Files.write(destino, archivo.getBytes(), StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.SYNC);
        return clave;
    }

    byte[] leer(String clave, String version) throws IOException {
        if (clave == null || (version != null && !clave.equals(version))) throw sinImagen();
        try {
            return Files.readAllBytes(directorio.resolve(clave));
        } catch (NoSuchFileException error) {
            throw sinImagen();
        }
    }

    void borrarAlConfirmar(String clave) {
        if (clave == null) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { borrar(clave); }
        });
    }

    private void borrar(String clave) {
        if (clave == null) return;
        try {
            Files.deleteIfExists(directorio.resolve(clave));
        } catch (IOException error) {
            LOG.warn("No se pudo limpiar la imagen {}", clave, error);
        }
    }

    private RecursoNoEncontradoException sinImagen() {
        return new RecursoNoEncontradoException("El producto no tiene esa imagen");
    }

    private boolean esJpegValido(MultipartFile archivo) throws IOException {
        try (var flujo = archivo.getInputStream(); var entrada = new MemoryCacheImageInputStream(flujo)) {
            var lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) return false;
            var lector = lectores.next();
            try {
                if (!"JPEG".equalsIgnoreCase(lector.getFormatName())) return false;
                lector.setInput(entrada);
                return lector.getWidth(0) <= 4096 && lector.getHeight(0) <= 4096 && lector.read(0) != null;
            } catch (javax.imageio.IIOException error) {
                return false;
            } finally {
                lector.dispose();
            }
        }
    }
}
