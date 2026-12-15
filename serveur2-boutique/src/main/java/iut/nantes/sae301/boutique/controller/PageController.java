package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Pages d'information (RGPD) et choix du bandeau cookies.
 *
 * Diagramme : Visiteur.consentementCookies. Le choix est gardé dans le cookie "consentementCookies"
 * (accepte / refuse) : ce cookie est strictement nécessaire pour ne pas reposer la question
 * à chaque page. Le cookie de confort "dernierLogin" (adresse e-mail pré-remplie) n'est posé
 * que si le visiteur a accepté.
 */
@Controller
public class PageController {

    public static final String COOKIE_CONSENTEMENT = "consentementCookies";
    public static final String COOKIE_DERNIER_LOGIN = "dernierLogin";
    public static final int SIX_MOIS_EN_SECONDES = 183 * 24 * 3600;

    @GetMapping("/confidentialite")
    public String confidentialite() {
        return "confidentialite";
    }

    @GetMapping("/mentions-legales")
    public String mentionsLegales() {
        return "mentions-legales";
    }

    @PostMapping("/cookies")
    public String choixCookies(@RequestParam(defaultValue = "refuser") String choix,
                               @RequestParam(defaultValue = "/") String retour, HttpServletResponse response) {
        boolean accepte = "accepter".equals(choix);
        response.addCookie(creerCookie(COOKIE_CONSENTEMENT, accepte ? "accepte" : "refuse", SIX_MOIS_EN_SECONDES));
        if (!accepte) {
            // Retrait du consentement : on efface le cookie de confort.
            response.addCookie(creerCookie(COOKIE_DERNIER_LOGIN, "", 0));
        }
        return "redirect:" + SessionUtilisateur.retourSur(retour);
    }

    /** Cookie limité au site, illisible par JavaScript (HttpOnly) et non envoyé par les sites tiers (SameSite). */
    public static Cookie creerCookie(String nom, String valeur, int dureeSecondes) {
        Cookie cookie = new Cookie(nom, valeur);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(dureeSecondes);
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }
}
