package iut.nantes.sae301.boutique.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.file.Path;

/**
 * Envoi d'une photo de don au navigateur (utilisé par l'espace client et par l'administration).
 *
 * HORS COURS : ResponseEntity permet de renvoyer un fichier (et ses en-têtes HTTP) au lieu d'une page JSP.
 * Les photos ne sont pas dans /static : elles ne sont visibles que par leur propriétaire et l'administrateur.
 */
final class PhotoReponse {

    private PhotoReponse() {
    }

    static ResponseEntity<Resource> envoyer(Path fichier) {
        String nom = fichier.getFileName().toString();
        MediaType type = nom.endsWith(".png") ? MediaType.IMAGE_PNG
                : nom.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=3600")
                .body(new FileSystemResource(fichier));
    }
}
