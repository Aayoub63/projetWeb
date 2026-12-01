package fr.donetvous.commun.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

/**
 * Une seule chaîne de filtres et un seul mécanisme d'authentification (la session),
 * pour tous les clients : le CSRF s'applique donc partout, sans exception.
 * Les droits sont vérifiés à trois niveaux : URL (ici), rôle (@PreAuthorize sur les
 * services d'administration) et propriété (dans chaque service métier).
 */
@Configuration
@EnableMethodSecurity
public class SecuriteConfig {

    private static final String MEMBRE = Role.MEMBRE.name();
    private static final String ADMIN = Role.ADMIN.name();

    @Bean
    SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
        ReponsesSecurite reponses = new ReponsesSecurite(requestCache);
        // Seules les pages HTML mémorisent la requête d'origine : un client API reçoit un 401
        // sans qu'une session soit créée pour lui.
        requestCache.setRequestMatcher(reponses.navigateur());

        http
            .authorizeHttpRequests(regles -> regles
                .requestMatchers("/css/**", "/js/**", "/favicon.ico", "/error", "/actuator/health/**").permitAll()
                .requestMatchers("/admin/**").hasRole(ADMIN)
                .requestMatchers("/moi").authenticated()
                .requestMatchers("/moi/**", "/conversations/**").hasRole(MEMBRE)
                .requestMatchers(HttpMethod.GET, "/annonces/nouvelle", "/annonces/*/modifier",
                        "/annonces/*/reservation", "/lots/nouveau", "/lots/*/reservation").hasRole(MEMBRE)
                .requestMatchers(HttpMethod.GET, "/", "/annonces", "/annonces/*", "/lots", "/lots/*",
                        "/utilisateurs/*", "/csrf", "/connexion", "/inscription").permitAll()
                .requestMatchers(HttpMethod.POST, "/inscription").anonymous()
                .requestMatchers("/annonces/**", "/lots/**").hasRole(MEMBRE)
                .anyRequest().authenticated())
            .formLogin(formulaire -> formulaire
                .loginPage(ReponsesSecurite.PAGE_CONNEXION)
                .loginProcessingUrl(ReponsesSecurite.PAGE_CONNEXION)
                .usernameParameter("email")
                .passwordParameter("motDePasse")
                .successHandler(reponses.succesConnexion())
                .failureHandler(reponses.echecConnexion())
                .permitAll())
            .logout(deconnexion -> deconnexion
                .logoutUrl("/deconnexion")
                .invalidateHttpSession(true)
                .deleteCookies("SESSION")
                .logoutSuccessHandler(reponses.succesDeconnexion()))
            .requestCache(cache -> cache.requestCache(requestCache))
            .exceptionHandling(erreurs -> erreurs
                .authenticationEntryPoint(reponses.pointEntree())
                .accessDeniedHandler(reponses.accesRefuse()))
            .headers(entetes -> entetes
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; "
                        + "form-action 'self'; frame-ancestors 'none'; base-uri 'self'")));
        return http.build();
    }

    @Bean
    PasswordEncoder encodeurMotDePasse() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
