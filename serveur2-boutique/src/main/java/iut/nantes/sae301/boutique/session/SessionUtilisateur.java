package iut.nantes.sae301.boutique.session;

import iut.nantes.sae301.boutique.entity.Utilisateur;
import iut.nantes.sae301.boutique.panier.Panier;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Tout ce que le site range dans la session HTTP, au même endroit (comme session.setAttribute("login", ...)
 * dans le projet JEE du cours) :
 *  - idUtilisateur et role : la personne connectée (absents pour un visiteur) ;
 *  - nomUtilisateur : affiché dans l'en-tête ;
 *  - panier : le panier, visiteur ou client ;
 *  - jetonCsrf : jeton secret recopié dans chaque formulaire POST (protection CSRF, CM5).
 */
public final class SessionUtilisateur {

    public static final String ID = "idUtilisateur";
    public static final String ROLE = "role";
    public static final String NOM = "nomUtilisateur";
    public static final String PANIER = "panier";
    public static final String JETON_CSRF = "jetonCsrf";

    public static final String ROLE_CLIENT = "CLIENT";
    public static final String ROLE_ADMIN = "ADMIN";

    private SessionUtilisateur() {
    }

    /**
     * Ouvre la session de l'utilisateur après vérification du mot de passe.
     * changeSessionId() donne un NOUVEL identifiant de session (protection contre la fixation
     * de session, CM5) tout en gardant le contenu, donc le panier du visiteur.
     */
    public static void connecter(HttpServletRequest request, Utilisateur utilisateur, String nomAffiche) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(ID, utilisateur.getId());
        session.setAttribute(ROLE, utilisateur.getRole());
        session.setAttribute(NOM, nomAffiche);
    }

    /** Déconnexion (diagramme : seDeconnecter) : la session entière est détruite. */
    public static void deconnecter(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static Long idUtilisateur(HttpSession session) {
        return (Long) session.getAttribute(ID);
    }

    public static boolean estClient(HttpSession session) {
        return ROLE_CLIENT.equals(session.getAttribute(ROLE));
    }

    public static boolean estAdmin(HttpSession session) {
        return ROLE_ADMIN.equals(session.getAttribute(ROLE));
    }

    /** Panier de la session ; il est créé au premier besoin. */
    public static Panier panier(HttpSession session) {
        Panier panier = (Panier) session.getAttribute(PANIER);
        if (panier == null) {
            panier = new Panier();
            session.setAttribute(PANIER, panier);
        }
        return panier;
    }

    /**
     * Adresse de retour sûre après connexion : seulement un chemin interne au site
     * ("/panier"), jamais une adresse externe ("//pirate.com"), pour éviter les redirections ouvertes.
     */
    public static String retourSur(String retour) {
        if (retour == null || !retour.startsWith("/") || retour.startsWith("//") || retour.contains("\\")
                || retour.contains("\r") || retour.contains("\n")) {
            return "/";
        }
        return retour;
    }
}
