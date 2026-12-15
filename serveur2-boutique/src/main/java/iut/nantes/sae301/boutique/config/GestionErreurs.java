package iut.nantes.sae301.boutique.config;

import iut.nantes.sae301.boutique.catalogue.CatalogueIndisponibleException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Filet de sécurité : aucune exception ne doit afficher une page d'erreur brute (400, 404, 500).
 * Chaque cas est transformé en redirection avec un message, ou en page d'erreur aux couleurs du site.
 *
 * HORS COURS : @ControllerAdvice / @ExceptionHandler (Spring appelle la méthode qui correspond
 * au type de l'exception, quel que soit le contrôleur qui l'a levée).
 */
@ControllerAdvice
public class GestionErreurs {

    private static final Logger journal = LoggerFactory.getLogger(GestionErreurs.class);

    /** Le serveur 1 ne répond pas : page claire avec le code 503 (service indisponible). */
    @ExceptionHandler(CatalogueIndisponibleException.class)
    public String catalogueIndisponible(CatalogueIndisponibleException e, Model model, HttpServletResponse response) {
        journal.warn("Serveur catalogue injoignable : {}", e.getCause() == null ? "?" : e.getCause().getMessage());
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        model.addAttribute("status", 503);
        model.addAttribute("message", CatalogueIndisponibleException.MESSAGE);
        return "error";
    }

    /** Photo trop lourde : refusée avant même d'arriver au contrôleur. */
    @ExceptionHandler({MaxUploadSizeExceededException.class, MultipartException.class})
    public String fichierTropGros(Exception e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("messageErreur", "Les photos sont trop lourdes : 5 Mo maximum par photo.");
        return "redirect:/dons/nouveau";
    }

    /** Lien modifié à la main (/jeux/abc), paramètre manquant, mauvaise méthode HTTP. */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class,
            HttpRequestMethodNotSupportedException.class})
    public String lienInvalide(Exception e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("messageErreur", "Ce lien n'est pas valide. Vous avez été ramené à l'accueil.");
        return "redirect:/";
    }

    /** Adresse inconnue : page 404 du site. */
    @ExceptionHandler(NoResourceFoundException.class)
    public String pageIntrouvable(Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("status", 404);
        return "error";
    }

    /** Tout le reste : erreur journalisée, page générique (sans détail technique pour l'utilisateur). */
    @ExceptionHandler(Exception.class)
    public String erreurInattendue(Exception e, Model model, HttpServletResponse response) {
        journal.error("Erreur inattendue", e);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        model.addAttribute("status", 500);
        return "error";
    }
}
