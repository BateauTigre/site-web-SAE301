package iut.nantes.sae301.catalogue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Point d'entrée du SERVEUR 1 (catalogue et stocks, port 8081).
 *
 * Même structure que SpringBootApplicationDemo du cours : héritage de SpringBootServletInitializer
 * pour pouvoir aussi déployer l'application en .war dans un Tomcat externe.
 */
@SpringBootApplication
public class CatalogueApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(CatalogueApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(CatalogueApplication.class);
    }
}
