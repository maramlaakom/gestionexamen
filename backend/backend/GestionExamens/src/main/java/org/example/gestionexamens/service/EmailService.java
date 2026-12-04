
package org.example.gestionexamens.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String expediteur;
    private final String frontendUrl;

    public EmailService(
            ObjectProvider<JavaMailSender> mailSender,
            @Value("${spring.mail.username:}") String expediteur,
            @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl) {

        this.mailSender = mailSender;
        this.expediteur = expediteur;
        this.frontendUrl = frontendUrl;
    }

    // Email après inscription
    public void envoyerDemandeRecue(String email, String prenom, String nom) {

        String texte = "Bonjour " + prenom + " " + nom + ",\n\n"
                + "Nous avons bien reçu votre demande d'inscription sur ExamManager.\n"
                + "Votre compte sera activé dès que l'administrateur l'aura validé.\n"
                + "Vous recevrez alors un nouvel email de confirmation.\n\n"
                + "Cordialement,\n"
                + "ExamManager";

        envoyer(email, "Votre demande d'inscription a bien été reçue", texte);
    }

    // Email après acceptation par l'administrateur
    public void envoyerCompteValide(String email, String prenom, String nom) {

        String texte = "Bonjour " + prenom + " " + nom + ",\n\n"
                + "Votre inscription a été validée par l'administrateur.\n"
                + "Vous pouvez maintenant vous connecter et consulter le planning de vos examens :\n"
                + frontendUrl + "/etudiant-login\n\n"
                + "Cordialement,\n"
                + "ExamManager";

        envoyer(email, "Votre compte ExamManager est validé", texte);
    }

    // Email après refus par l'administrateur
    public void envoyerDemandeRefusee(String email, String prenom, String nom) {

        String texte = "Bonjour " + prenom + " " + nom + ",\n\n"
                + "Votre demande d'inscription n'a pas été acceptée par l'administrateur.\n"
                + "Si vous pensez qu'il s'agit d'une erreur, veuillez contacter l'administration.\n\n"
                + "Cordialement,\n"
                + "ExamManager";

        envoyer(email, "Votre demande d'inscription ExamManager", texte);
    }

    // Planning d'examens (étudiants et surveillants)
    public void envoyerPlanning(String email, String lignes) {
        envoyer(email, "Votre planning d'examens",
                "Bonjour,\n\nVoici vos affectations :\n\n" + lignes
                        + "\nRetrouvez tous les détails dans votre espace : " + frontendUrl + "\n\nCordialement,\nExamManager");
    }

    // Email pour mot de passe oublié
    public void envoyerReinitialisation(
            String email,
            String prenom,
            String nom,
            String lien,
            int minutes) {

        String texte = "Bonjour " + prenom + " " + nom + ",\n\n"
                + "Vous avez demandé à réinitialiser votre mot de passe ExamManager.\n"
                + "Cliquez sur le lien ci-dessous pour choisir un nouveau mot de passe "
                + "(valable " + minutes + " minutes, utilisable une seule fois) :\n\n"
                + lien + "\n\n"
                + "Si vous n'êtes pas à l'origine de cette demande, ignorez simplement cet email : "
                + "votre mot de passe actuel reste inchangé.\n\n"
                + "Cordialement,\n"
                + "ExamManager";

        envoyer(email, "Réinitialisation de votre mot de passe ExamManager", texte);
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }

    // Méthode principale d'envoi des emails
    private void envoyer(String destinataire, String sujet, String texte) {

        if (destinataire == null || destinataire.isBlank()) {
            log.error("Email non envoyé : adresse destinataire vide !");
            return;
        }

        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null) {
            log.error("JavaMailSender non configuré ! Vérifiez application.properties.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(expediteur);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(texte);

            sender.send(message);

            log.info("Email envoyé avec succès à {}", destinataire);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email à {} :",
                    destinataire, e);
        }
    }
}
