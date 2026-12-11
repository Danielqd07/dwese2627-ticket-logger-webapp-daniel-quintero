package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Servicio para la gestión de ficheros subidos por el usuario.
 * <p>
 * Los archivos se almacenan en un directorio externo configurado mediante la
 * propiedad {@code app.upload-root}. Dentro de ese directorio se utiliza el
 * subdirectorio {@code /uploads} para las imágenes de usuario.
 * <p>
 * Ejemplo de configuración:
 * <ul>
 *     <li>application.properties: app.upload-root=${APP_UPLOAD_PATH}</li>
 *     <li>.env: APP_UPLOAD_PATH=./ticket-logger-images</li>
 * </ul>
 * Luego Spring Boot sirve ese directorio con
 * {@code spring.web.resources.static-locations=classpath:/static/,file:${app.upload-root}/}.
 * De este modo, cualquier archivo guardado en {@code ${app.upload-root}/uploads/loquesea.png}
 * será accesible vía {@code /uploads/loquesea.png}.
 */
@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    /**
     * Directorio raíz donde se almacenan ficheros externos.
     * Se obtiene de la propiedad {@code app.upload-root}.
     */
    @Value("${app.upload-root}")
    private String uploadRootPath;

    /**
     * Subdirectorio para las subidas de usuario dentro de {@code uploadRootPath}.
     * No lleva barra inicial para que Path.resolve lo combine correctamente.
     */
    private static final String UPLOADS_SUBDIR = "uploads";

    /**
     * Guarda un archivo en el sistema de archivos y devuelve la ruta web relativa
     * para acceder al fichero (por ejemplo {@code /uploads/uuid.png}).
     *
     * @param file el archivo a guardar.
     * @return la ruta web del archivo guardado, o {@code null} si ocurre un error.
     */
    public String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            logger.warn("Intento de guardar un archivo nulo o vacío.");
            return null;
        }
        try {
            // Nombre original y extensión
            String originalFilename = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFilename);
            // Generar un nombre único
            String uniqueFileName = UUID.randomUUID().toString();
            if (!fileExtension.isBlank()) {
                uniqueFileName += "." + fileExtension;
            }
            // Directorio base de uploads: <uploadRootPath>/uploads/
            Path uploadsDir = Paths.get(uploadRootPath).resolve(UPLOADS_SUBDIR);
            // Crear directorios si no existen
            Files.createDirectories(uploadsDir);
            // Ruta completa del archivo
            Path filePath = uploadsDir.resolve(uniqueFileName);
            // Guardar bytes
            Files.write(filePath, file.getBytes());
            logger.info("Archivo {} guardado con éxito en {}", uniqueFileName, filePath);
            // Devolvemos la ruta web que usará la vista: /uploads/<nombre>
            return "/" + UPLOADS_SUBDIR + "/" + uniqueFileName;
        } catch (IOException e) {
            logger.error("Error al guardar el archivo: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Elimina un archivo del sistema de archivos.
     * Admite tanto el nombre de fichero bruto (ej. {@code abc.png})
     * como una ruta web con prefijo {@code /uploads/abc.png}.
     *
     * @param filePathOrWebPath el nombre del archivo o la ruta web relativa.
     */
    public void deleteFile(String filePathOrWebPath) {
        if (filePathOrWebPath == null || filePathOrWebPath.isBlank()) {
            logger.warn("Se ha intentado eliminar un archivo con nombre/ruta vacío.");
            return;
        }
        try {
            // Si viene como /uploads/xxxx, lo normalizamos al nombre de fichero
            String fileName = normalizeFileName(filePathOrWebPath);

            Path uploadsDir = Paths.get(uploadRootPath).resolve(UPLOADS_SUBDIR);
            Path filePath = uploadsDir.resolve(fileName).normalize();

            // Seguridad: no permitir borrar nada fuera del directorio de uploads
            if (!filePath.startsWith(uploadsDir.normalize())) {
                logger.warn("Ruta fuera del directorio de uploads, no se elimina: {}", filePath);
                return;
            }

            Files.deleteIfExists(filePath);
            logger.info("Archivo {} eliminado con éxito ({})", fileName, filePath);
        } catch (IOException e) {
            logger.error("Error al eliminar el archivo {}: {}", filePathOrWebPath, e.getMessage(), e);
        }
    }

    /**
     * Obtiene la extensión del archivo (sin el punto).
     *
     * @param fileName el nombre del archivo.
     * @return la extensión del archivo o cadena vacía si no tiene extensión.
     */
    private String getFileExtension(String fileName) {
        if (fileName != null) {
            int lastDot = fileName.lastIndexOf('.');
            if (lastDot > 0 && lastDot < fileName.length() - 1) {
                return fileName.substring(lastDot + 1).toLowerCase();
            }
        }
        return "";
    }

    /**
     * Convierte una ruta web tipo {@code /uploads/abc.png} en el nombre de fichero {@code abc.png}.
     */
    private String normalizeFileName(String filePathOrWebPath) {
        String prefix = "/" + UPLOADS_SUBDIR + "/";
        if (filePathOrWebPath.startsWith(prefix)) {
            return filePathOrWebPath.substring(prefix.length());
        }
        return filePathOrWebPath;
    }
}
