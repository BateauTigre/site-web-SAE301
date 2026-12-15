package iut.nantes.sae301.catalogue.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration web du serveur 1 : branche l'intercepteur de clé d'API sur /api/**.
 * (La console H2, sur /h2-console, n'est pas concernée.)
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private CleApiInterceptor cleApiInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cleApiInterceptor).addPathPatterns("/api/**");
    }
}
