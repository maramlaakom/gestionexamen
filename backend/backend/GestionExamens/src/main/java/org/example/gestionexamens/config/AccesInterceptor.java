package org.example.gestionexamens.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.Map;

/**
 * Contrôle d'accès de l'API :
 *  - /api/auth/**, /api/referentiel et la liste des classes : publics ;
 *  - /api/espace/etudiant/{id}/** et /api/espace/enseignant/{id}/** : la personne elle-même (ou l'admin) ;
 *  - tout le reste : administrateur.
 */
@Configuration
public class AccesInterceptor implements WebMvcConfigurer, HandlerInterceptor {

    private final Jetons jetons;

    public AccesInterceptor(Jetons jetons) {
        this.jetons = jetons;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**", "/api/referentiel");
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        if ("OPTIONS".equals(req.getMethod())) return true;
        String motif = String.valueOf(req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        if ("GET".equals(req.getMethod()) && "/api/classes".equals(motif)) return true;

        String entete = req.getHeader("Authorization");
        Jetons.Session s = jetons.lire(entete != null && entete.startsWith("Bearer ") ? entete.substring(7) : null);
        if (s == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Veuillez vous reconnecter");
        if ("ADMIN".equals(s.role())) return true;

        Map<String, String> vars = (Map<String, String>) req.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        String prefixe = "/api/espace/" + s.role().toLowerCase() + "/{id}/";
        if (motif.startsWith(prefixe) && vars != null && String.valueOf(s.id()).equals(vars.get("id"))) return true;

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé");
    }
}
