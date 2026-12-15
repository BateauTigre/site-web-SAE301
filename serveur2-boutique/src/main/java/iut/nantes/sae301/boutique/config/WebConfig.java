package iut.nantes.sae301.boutique.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration web du serveur 2 : branche le contrôle d'accès sur toutes les pages,
 * sauf les fichiers statiques (CSS, JavaScript, images) et la page d'erreur.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private ControleAccesInterceptor controleAccesInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(controleAccesInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/error", "/favicon.ico");
    }
}
