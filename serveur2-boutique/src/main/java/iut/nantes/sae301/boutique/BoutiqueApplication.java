package iut.nantes.sae301.boutique;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Point d'entrée du SERVEUR 2 (site web de la boutique, pages JSP, port 8080).
 *
 * Même structure que SpringBootApplicationDemo du cours. Le serveur 1 (catalogue, port 8081)
 * doit être démarré pour que le catalogue s'affiche ; sinon le site affiche un message clair.
 */
@SpringBootApplication
public class BoutiqueApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(BoutiqueApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(BoutiqueApplication.class);
    }
}
