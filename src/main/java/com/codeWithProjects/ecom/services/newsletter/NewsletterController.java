package com.codeWithProjects.ecom.services.newsletter;

import com.codeWithProjects.ecom.dto.NewsletterDto;
import com.codeWithProjects.ecom.dto.NewsletterRequestDto;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.repository.NewsletterRepository;
import com.codeWithProjects.ecom.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/newsletter")
@RequiredArgsConstructor
public class NewsletterController {

    private final NewsletterRepository newsletterRepository;
    private final NewsletterService newsletterService;
    private final UserRepository userRepository;

    // ✅ 1. Récupérer tous les emails existants
    @GetMapping("/all")
    public ResponseEntity<List<com.codeWithProjects.ecom.entity.Newsletter>> getAllEmails() {
        return ResponseEntity.ok(newsletterRepository.findAll());
    }

    // ✅ 2. Envoyer une newsletter aux emails sélectionnés
    @PostMapping("/send")
    public ResponseEntity<String> sendNewsletter(@RequestBody @Valid NewsletterRequestDto newsletterRequest) {
    
        if (newsletterRequest.getEmails() == null || newsletterRequest.getEmails().isEmpty()) {
            return ResponseEntity.badRequest().body("La liste des emails ne peut pas être vide.");
        }
        if (newsletterRequest.getSubject() == null || newsletterRequest.getSubject().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Le sujet est requis.");
        }
        if (newsletterRequest.getContent() == null || newsletterRequest.getContent().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Le contenu est requis.");
        }
    
        // appelle du service
        int[] results = newsletterService.sendNewsletter(
            newsletterRequest.getEmails(),
            newsletterRequest.getSubject(),
            newsletterRequest.getContent()
        );
    
        int successCount = results[0];
        int failureCount = results[1];
    
        if (failureCount == 0) {
            return ResponseEntity.ok("✅ Newsletter envoyée à tous les destinataires !");
        } else {
            return ResponseEntity.ok("⚠️ Newsletter envoyée partiellement : " + successCount + " réussites, " + failureCount + " échecs.");
        }
    }
    

    @PostMapping("/invite")
    public ResponseEntity<String> inscrireInvite(@RequestBody @Valid NewsletterDto dto) {
        newsletterService.inscrireInvite(dto.getEmail());
        return ResponseEntity.ok("Inscription réussie !");
    }
    
    
        @PostMapping("/client/{userId}")
        public ResponseEntity<String> inscrireClient(@PathVariable Long userId) {
            newsletterService.inscrireClient(userId);
            return ResponseEntity.ok("Inscription client réussie !");
        }
}
