package org.example.gestionexamens.config;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Sessions en mémoire : un jeton aléatoire par connexion (perdu au redémarrage du serveur). */
@Component
public class Jetons {
    public record Session(Long id, String role, long expiration) {}

    private static final long DUREE_MS = 8 * 60 * 60 * 1000L;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String creer(Long id, String role) {
        byte[] b = new byte[32];
        random.nextBytes(b);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        sessions.put(jeton, new Session(id, role, System.currentTimeMillis() + DUREE_MS));
        return jeton;
    }

    public Session lire(String jeton) {
        Session s = jeton == null ? null : sessions.get(jeton);
        if (s != null && s.expiration() < System.currentTimeMillis()) {
            sessions.remove(jeton);
            return null;
        }
        return s;
    }

    public void supprimer(String jeton) {
        if (jeton != null) sessions.remove(jeton);
    }

    public void deconnecterUtilisateur(Long id) {
        sessions.values().removeIf(s -> s.id().equals(id));
    }
}
