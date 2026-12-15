package iut.nantes.sae301.catalogue.config;

import iut.nantes.sae301.commun.ApiCatalogue;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Vérifie que chaque appel à /api vient bien du serveur 2 (clé partagée dans l'en-tête X-Cle-Api).
 * Sans cela, n'importe qui connaissant l'adresse du serveur 1 pourrait réserver du stock
 * ou modifier des prix.
 *
 * HORS COURS : HandlerInterceptor. Spring appelle preHandle AVANT le contrôleur ;
 * si elle renvoie false, le contrôleur n'est pas appelé.
 */
@Component
public class CleApiInterceptor implements HandlerInterceptor {

    @Value("${catalogue.api.cle}")
    private String cleAttendue;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String cleRecue = request.getHeader(ApiCatalogue.ENTETE_CLE);
        if (cleAttendue.equals(cleRecue)) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"Clé d'API absente ou incorrecte.\"}");
        return false;
    }
}
