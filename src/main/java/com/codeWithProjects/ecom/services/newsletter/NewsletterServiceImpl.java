package com.codeWithProjects.ecom.services.newsletter;

import com.codeWithProjects.ecom.entity.Newsletter;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.repository.NewsletterRepository;
import com.codeWithProjects.ecom.repository.UserRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsletterServiceImpl implements NewsletterService {

    private final NewsletterRepository newsletterRepository;
    private final JavaMailSender mailSender;
    private final UserRepository userRepository;
    @Override
    public int[] sendNewsletter(List<String> emails, String subject, String content) {
        int successCount = 0;
        int failureCount = 0;
    
        for (String email : emails) {
            try {
                if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    System.err.println("Email invalide : " + email);
                    failureCount++;
                    continue;
                }
    
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
    
                helper.setFrom("tansikgroupe@gmail.com");
                helper.setTo(email);
                helper.setSubject(subject);
                helper.setText(content, true);
    
                mailSender.send(message);
                successCount++;
    
            } catch (Exception e) {
                System.err.println("Erreur lors de l'envoi à : " + email + ", mais on continue");
                e.printStackTrace();
                failureCount++;
                // ✅ Ne pas throw ici !
            }
        }
    
        return new int[] { successCount, failureCount };
    }
    
    @Override
    public void inscrireInvite(String email) {
        if (newsletterRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Cet email est déjà inscrit");
        }
        Newsletter newsletter = new Newsletter();
        newsletter.setEmail(email);
        newsletter.setUser(null);
        newsletterRepository.save(newsletter);
    }

    @Override
    public void inscrireClient(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        if (newsletterRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Déjà inscrit à la newsletter");
        }

        Newsletter newsletter = new Newsletter();
        newsletter.setEmail(user.getEmail());
        newsletter.setUser(user);
        newsletterRepository.save(newsletter);
    }
}
