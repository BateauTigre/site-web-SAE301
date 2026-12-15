package iut.nantes.sae301.boutique.config;

import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Contrôle d'accès de tout le site, AVANT chaque contrôleur :
 *  1. jeton CSRF : créé dans la session, puis vérifié pour chaque formulaire POST ;
 *  2. pages client (/compte, /commande, /dons, /avis) : il faut être connecté comme client,
 *     sinon redirection vers la connexion (avec retour à la page demandée ensuite) ;
 *  3. espace administrateur (/admin) : isolé et réservé au rôle ADMIN (exigence du dossier).
 *
 * HORS COURS : HandlerInterceptor. C'est l'équivalent de la vérification
 * "if (session == null || session.getAttribute("login") == null) sendRedirect(...)" du cours
 * (session-private.jsp), écrite une seule fois pour toutes les pages au lieu d'être recopiée.
 */
@Component
public class ControleAccesInterceptor implements HandlerInterceptor {

    public static final String PARAMETRE_CSRF = "_csrf";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(true);
        if (session.getAttribute(SessionUtilisateur.JETON_CSRF) == null) {
            session.setAttribute(SessionUtilisateur.JETON_CSRF, UUID.randomUUID().toString());
        }
        String chemin = request.getRequestURI().substring(request.getContextPath().length());

        // 1. Protection CSRF : un site pirate ne connaît pas le jeton de la session.
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String jetonRecu = request.getParameter(PARAMETRE_CSRF);
            if (!session.getAttribute(SessionUtilisateur.JETON_CSRF).equals(jetonRecu)) {
                rediriger(request, response, "/", "La page a expiré. Merci de recommencer votre action.");
                return false;
            }
        }

        // 3. Espace administrateur
        if (chemin.startsWith("/admin")) {
            if (SessionUtilisateur.estAdmin(session)) {
                return true;
            }
            if (SessionUtilisateur.estClient(session)) {
                rediriger(request, response, "/", "Cette page est réservée à l'administration de la boutique.");
            } else {
                rediriger(request, response, "/connexion",
                        "Connectez-vous avec un compte administrateur pour accéder à cette page.");
            }
            return false;
        }

        // 2. Pages réservées aux clients
        if (chemin.startsWith("/compte") || chemin.startsWith("/commande") || chemin.startsWith("/dons")
                || chemin.startsWith("/avis")) {
            if (SessionUtilisateur.estClient(session)) {
                return true;
            }
            if (SessionUtilisateur.estAdmin(session)) {
                rediriger(request, response, "/admin", "Cette page est réservée aux clients.");
                return false;
            }
            // Après connexion, on revient sur la page demandée (le panier pour une commande).
            String retour = "GET".equalsIgnoreCase(request.getMethod()) ? chemin : "/panier";
            String message = chemin.startsWith("/commande")
                    ? "Connectez-vous ou créez un compte pour valider votre commande. Votre panier est conservé."
                    : "Connectez-vous pour accéder à cette page.";
            rediriger(request, response, "/connexion?retour=" + URLEncoder.encode(retour, StandardCharsets.UTF_8), message);
            return false;
        }
        return true;
    }

    /**
     * Redirige en laissant un message "flash" : il est gardé en session le temps d'une seule
     * redirection puis affiché par la page suivante (même mécanisme que RedirectAttributes).
     */
    private void rediriger(HttpServletRequest request, HttpServletResponse response, String cible, String message)
            throws Exception {
        FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
        flash.put("messageErreur", message);
        RequestContextUtils.saveOutputFlashMap(cible, request, response);
        response.sendRedirect(request.getContextPath() + cible);
    }
}
