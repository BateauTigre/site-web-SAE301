package iut.nantes.sae301.boutique.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Contrôle des photos envoyées : type réel, taille, nombre, nom aléatoire, pas de sortie du dossier. */
class StockagePhotosServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @TempDir
    Path dossier;

    private MultipartFile photo(String nom, String type, byte[] contenu) {
        return new MockMultipartFile("photos", nom, type, contenu);
    }

    @Test
    void photoValideEnregistreeSousUnNomAleatoire() throws Exception {
        StockagePhotosService service = new StockagePhotosService(dossier.toString());
        List<String> noms = service.enregistrer(List.of(photo("ma photo.PNG", "image/png", PNG)));
        assertEquals(1, noms.size());
        assertTrue(noms.get(0).matches(StockagePhotosService.MOTIF_NOM));
        assertTrue(Files.exists(dossier.resolve(noms.get(0))));
        assertTrue(service.chemin(noms.get(0)).isPresent());
    }

    @Test
    void fauxFichierImageRefuse() {
        StockagePhotosService service = new StockagePhotosService(dossier.toString());
        assertThrows(PhotoInvalideException.class,
                () -> service.enregistrer(List.of(photo("virus.png", "image/png", "MZ...".getBytes()))));
        assertThrows(PhotoInvalideException.class,
                () -> service.enregistrer(List.of(photo("page.html", "text/html", PNG))));
    }

    @Test
    void tropDePhotosOuTropLourdeRefusee() {
        StockagePhotosService service = new StockagePhotosService(dossier.toString());
        MultipartFile p = photo("a.png", "image/png", PNG);
        assertThrows(PhotoInvalideException.class, () -> service.enregistrer(List.of(p, p, p, p)));
        byte[] lourd = new byte[(int) StockagePhotosService.TAILLE_MAX_OCTETS + 1];
        System.arraycopy(PNG, 0, lourd, 0, PNG.length);
        assertThrows(PhotoInvalideException.class, () -> service.enregistrer(List.of(photo("b.png", "image/png", lourd))));
    }

    @Test
    void nomsDangereuxIgnores() {
        StockagePhotosService service = new StockagePhotosService(dossier.toString());
        assertTrue(service.chemin("../application.properties").isEmpty());
        assertTrue(service.chemin("..%2F..%2Fetc%2Fpasswd").isEmpty());
        assertTrue(service.chemin(null).isEmpty());
    }
}
