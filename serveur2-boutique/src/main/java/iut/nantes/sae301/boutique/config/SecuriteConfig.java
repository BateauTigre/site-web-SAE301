package iut.nantes.sae301.boutique.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Hachage des mots de passe.
 *
 * HORS COURS : BCryptPasswordEncoder (module spring-security-crypto, seul morceau de Spring Security
 * utilisé). Le CM5 demande "hachage + sel" : BCrypt tire un sel aléatoire pour chaque mot de passe
 * et le range dans l'empreinte ($2a$10$<sel><hachage>). Le calcul est volontairement lent
 * (coût 10), ce qui rend les attaques par force brute très coûteuses.
 */
@Configuration
public class SecuriteConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
