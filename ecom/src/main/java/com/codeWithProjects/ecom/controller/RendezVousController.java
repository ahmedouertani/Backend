package com.codeWithProjects.ecom.controller;


import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.RendezVousDto;
import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.services.customer.randezvous.RendezVousService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/rendezvous")
@RequiredArgsConstructor
public class RendezVousController {

    private final RendezVousService rendezVousService;


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RendezVousDto>> getRendezVousByUserId(@PathVariable Long userId) {
        List<RendezVousDto> rendezvous = rendezVousService.getRendezVousByUserId(userId);
        return ResponseEntity.ok(rendezvous);
    }
    
    @PostMapping("/public")
    public ResponseEntity<?> prendreRendezVousPublic(@RequestBody RendezVousDto dto) {
        try {
            rendezVousService.prendreRendezVousPublic(dto);
            return ResponseEntity.ok(Collections.singletonMap("message", "Rendez-vous enregistré !"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                .body(Collections.singletonMap("error", e.getMessage()));
        }
    }
    
    @PostMapping("/auth/{userId}")
    public ResponseEntity<?> prendreRendezVousAuth(@PathVariable Long userId, @RequestBody RendezVousDto dto) {
        try {
            rendezVousService.prendreRendezVousAuthentifie(userId, dto);
            return ResponseEntity.ok(Collections.singletonMap("message", "Rendez-vous enregistré !"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                .body(Collections.singletonMap("error", e.getMessage()));
        }}
        @GetMapping("/all")
    public ResponseEntity<List<RendezVousDto>> getAllRendezVouz() {
        List<RendezVousDto> rendezvous = rendezVousService.getAllRendezVous();
        return ResponseEntity.ok(rendezvous);
    }
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            rendezVousService.updateRendezVousStatus(id, OrderStatus.valueOf(status.toUpperCase()));
            return ResponseEntity.ok(Collections.singletonMap("message", "Statut mis à jour avec succès"));
            // ✅ Retourne un objet JSON : { "message" : "Statut mis à jour avec succès" }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Collections.singletonMap("error", "Erreur lors de la mise à jour du statut"));
        }
    }
    @PutMapping("/{rendezVousId}/cancel/{userId}")
public ResponseEntity<String> annulerRendezVous(
    @PathVariable Long rendezVousId,
    @PathVariable Long userId
) {
    rendezVousService.annulerRendezVous(rendezVousId, userId);
    return ResponseEntity.ok("✅ Rendez-vous annulé avec succès !");
}
@PutMapping("/rendezvous/{rendezVousId}/update-heure/{userId}")
public ResponseEntity<String> updateHeureRendezVous(
        @PathVariable Long rendezVousId,
        @PathVariable Long userId,
        @RequestBody String nouvelleHeure // exemple "15:00"
) {
    LocalTime heure = LocalTime.parse(nouvelleHeure);
    rendezVousService.updateHeureRendezVous(rendezVousId, userId, heure);
    return ResponseEntity.ok("✅ Heure du rendez-vous mise à jour !");
}

}

