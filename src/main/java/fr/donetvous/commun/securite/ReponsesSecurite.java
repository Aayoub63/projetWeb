package fr.donetvous.commun.securite;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.accept.HeaderContentNegotiationStrategy;

/**
 * Réponses de sécurité négociées : un navigateur (Accept: text/html) est redirigé,
 * un client API reçoit un code HTTP et un corps application/problem+json.
 */
public final class ReponsesSecurite {

    public static final String PAGE_CONNEXION = "/connexion";

    private final RequestMatcher navigateur;
    private final RequestCache requestCache;

    public ReponsesSecurite(RequestCache requestCache) {
        MediaTypeRequestMatcher html = new MediaTypeRequestMatcher(new HeaderContentNegotiationStrategy(), MediaType.TEXT_HTML);
        html.setIgnoredMediaTypes(Set.of(MediaType.ALL));
        this.navigateur = html;
        this.requestCache = requestCache;
    }

    /** Reconnaît une requête de navigateur (Accept: text/html). */
    public RequestMatcher navigateur() {
        return navigateur;
    }

    /** Sans session : redirection vers la connexion (HTML) ou 401 en problem+json (API). */
    public AuthenticationEntryPoint pointEntree() {
        LoginUrlAuthenticationEntryPoint redirection = new LoginUrlAuthenticationEntryPoint(PAGE_CONNEXION);
        return (requete, reponse, exception) -> {
            if (navigateur.matches(requete)) {
                requestCache.saveRequest(requete, reponse);
                redirection.commence(requete, reponse, exception);
            } else {
                // La RFC 9110 impose un défi avec un 401 ; il n'existe pas de schéma standard
                // pour une session par cookie, d'où ce schéma explicite, ignoré par les navigateurs.
                reponse.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Session realm=\"donetvous\", connexion=\"" + PAGE_CONNEXION + "\"");
                ecrireProbleme(reponse, HttpStatus.UNAUTHORIZED, "Authentification requise.");
            }
        };
    }

    /** Accès refusé : page 403 (HTML) ou 403 en problem+json (API). */
    public AccessDeniedHandler accesRefuse() {
        return (requete, reponse, exception) -> {
            if (navigateur.matches(requete)) {
                reponse.sendError(HttpStatus.FORBIDDEN.value());
            } else {
                ecrireProbleme(reponse, HttpStatus.FORBIDDEN, "Accès refusé.");
            }
        };
    }

    /** Connexion réussie : retour à la page demandée (HTML) ou 204 (API). */
    public AuthenticationSuccessHandler succesConnexion() {
        SavedRequestAwareAuthenticationSuccessHandler redirection = new SavedRequestAwareAuthenticationSuccessHandler();
        redirection.setRequestCache(requestCache);
        redirection.setDefaultTargetUrl("/");
        return (requete, reponse, authentification) -> {
            if (navigateur.matches(requete)) {
                redirection.onAuthenticationSuccess(requete, reponse, authentification);
            } else {
                reponse.setStatus(HttpStatus.NO_CONTENT.value());
            }
        };
    }

    /** Connexion refusée : retour au formulaire (HTML) ou 401 (API). */
    public AuthenticationFailureHandler echecConnexion() {
        return (requete, reponse, exception) -> {
            if (navigateur.matches(requete)) {
                reponse.sendRedirect(requete.getContextPath() + PAGE_CONNEXION + "?erreur");
            } else {
                ecrireProbleme(reponse, HttpStatus.UNAUTHORIZED, "Identifiants invalides ou compte suspendu.");
            }
        };
    }

    /** Déconnexion : retour à l'accueil (HTML) ou 204 (API). */
    public LogoutSuccessHandler succesDeconnexion() {
        return (requete, reponse, authentification) -> {
            if (navigateur.matches(requete)) {
                reponse.setStatus(HttpStatus.SEE_OTHER.value());
                reponse.setHeader(HttpHeaders.LOCATION, requete.getContextPath() + "/");
            } else {
                reponse.setStatus(HttpStatus.NO_CONTENT.value());
            }
        };
    }

    private static void ecrireProbleme(HttpServletResponse reponse, HttpStatus statut, String detail) throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        reponse.setCharacterEncoding("UTF-8");
        reponse.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        reponse.getWriter().write("{\"type\":\"about:blank\",\"title\":\"" + statut.getReasonPhrase()
                + "\",\"status\":" + statut.value() + ",\"detail\":\"" + detail + "\"}");
    }
}
