package iut.nantes.sae301.boutique.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * Enregistrement des photos envoyées avec une fiche de don, dans le dossier uploads/.
 *
 * HORS COURS : envoi de fichiers (formulaire multipart/form-data, MultipartFile).
 * Règles demandées par l'analyse (sécurité et performance) :
 *  - chaque fichier est RENOMMÉ avec un UUID : le nom choisi par l'utilisateur n'est jamais utilisé
 *    (pas de "../../" ni d'écrasement d'un autre fichier) ;
 *  - 5 Mo maximum par photo (aussi limité dans application.properties) ;
 *  - seulement jpg, png ou webp : extension, type annoncé ET premiers octets du fichier vérifiés ;
 *  - 3 photos maximum par fiche.
 */
@Service
public class StockagePhotosService {

    public static final long TAILLE_MAX_OCTETS = 5L * 1024 * 1024;
    public static final int NOMBRE_MAX = 3;
    /** Nom d'un fichier enregistré : UUID + extension autorisée. */
    public static final String MOTIF_NOM = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)";

    private static final Map<String, String> EXTENSIONS = Map.of(
            "jpg", "jpg", "jpeg", "jpg", "png", "png", "webp", "webp");

    private final Path dossier;

    public StockagePhotosService(@Value("${boutique.uploads.dossier:uploads}") String dossier) {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    /**
     * Vérifie puis enregistre les photos. Rien n'est enregistré si une seule photo est refusée.
     *
     * @return les noms des fichiers enregistrés (UUID.ext)
     */
    public List<String> enregistrer(List<MultipartFile> photos) {
        List<MultipartFile> nonVides = new ArrayList<>();
        if (photos != null) {
            for (MultipartFile photo : photos) {
                if (photo != null && !photo.isEmpty()) {
                    nonVides.add(photo);
                }
            }
        }
        if (nonVides.size() > NOMBRE_MAX) {
            throw new PhotoInvalideException("Vous pouvez joindre " + NOMBRE_MAX + " photos au maximum.");
        }
        List<String> extensions = new ArrayList<>();
        for (MultipartFile photo : nonVides) {
            extensions.add(verifier(photo));
        }
        List<String> noms = new ArrayList<>();
        try {
            Files.createDirectories(dossier);
            for (int i = 0; i < nonVides.size(); i++) {
                String nom = UUID.randomUUID() + "." + extensions.get(i);
                try (InputStream entree = nonVides.get(i).getInputStream()) {
                    Files.copy(entree, dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
                }
                noms.add(nom);
            }
        } catch (IOException e) {
            supprimer(noms);
            throw new PhotoInvalideException("Les photos n'ont pas pu être enregistrées. Réessayez.");
        }
        return noms;
    }

    /** Chemin d'une photo enregistrée, ou vide si le nom n'a pas le format attendu (protection). */
    public Optional<Path> chemin(String nom) {
        if (nom == null || !nom.matches(MOTIF_NOM)) {
            return Optional.empty();
        }
        Path fichier = dossier.resolve(nom).normalize();
        if (!fichier.startsWith(dossier) || !Files.isRegularFile(fichier)) {
            return Optional.empty();
        }
        return Optional.of(fichier);
    }

    public void supprimer(List<String> noms) {
        for (String nom : noms) {
            chemin(nom).ifPresent(fichier -> {
                try {
                    Files.deleteIfExists(fichier);
                } catch (IOException ignoree) {
                    // fichier déjà absent : rien à faire
                }
            });
        }
    }

    /** @return l'extension normalisée (jpg, png ou webp) si la photo est acceptée */
    private String verifier(MultipartFile photo) {
        if (photo.getSize() > TAILLE_MAX_OCTETS) {
            throw new PhotoInvalideException("« " + nomAffiche(photo) + " » dépasse 5 Mo.");
        }
        String original = photo.getOriginalFilename() == null ? "" : photo.getOriginalFilename();
        int point = original.lastIndexOf('.');
        String extension = point < 0 ? "" : original.substring(point + 1).toLowerCase(Locale.ROOT);
        String normalisee = EXTENSIONS.get(extension);
        String type = photo.getContentType() == null ? "" : photo.getContentType().toLowerCase(Locale.ROOT);
        if (normalisee == null || !type.startsWith("image/")) {
            throw new PhotoInvalideException("« " + nomAffiche(photo) + " » n'est pas une image jpg, png ou webp.");
        }
        if (!signatureValide(photo, normalisee)) {
            throw new PhotoInvalideException("« " + nomAffiche(photo) + " » n'est pas une vraie image " + normalisee + ".");
        }
        return normalisee;
    }

    /** Vérifie les premiers octets ("nombre magique") : un .exe renommé en .jpg est refusé. */
    private boolean signatureValide(MultipartFile photo, String extension) {
        byte[] debut = new byte[12];
        int lus;
        try (InputStream entree = photo.getInputStream()) {
            lus = entree.readNBytes(debut, 0, debut.length);
        } catch (IOException e) {
            return false;
        }
        return switch (extension) {
            case "jpg" -> lus >= 3 && (debut[0] & 0xFF) == 0xFF && (debut[1] & 0xFF) == 0xD8 && (debut[2] & 0xFF) == 0xFF;
            case "png" -> lus >= 8 && (debut[0] & 0xFF) == 0x89 && debut[1] == 'P' && debut[2] == 'N' && debut[3] == 'G';
            case "webp" -> lus >= 12 && debut[0] == 'R' && debut[1] == 'I' && debut[2] == 'F' && debut[3] == 'F'
                    && debut[8] == 'W' && debut[9] == 'E' && debut[10] == 'B' && debut[11] == 'P';
            default -> false;
        };
    }

    private String nomAffiche(MultipartFile photo) {
        String nom = photo.getOriginalFilename();
        if (nom == null || nom.isBlank()) {
            return "photo";
        }
        return nom.length() > 40 ? nom.substring(0, 40) + "…" : nom;
    }
}
