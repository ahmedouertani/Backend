package com.codeWithProjects.ecom.services.events;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.codeWithProjects.ecom.dto.DemandeDto;
import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.entity.DemandeEvents;
import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.exeptions.ValidationExeption;
import com.codeWithProjects.ecom.repository.DemandeEventsRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reservation-events")
@RequiredArgsConstructor
public class ReservationEventsController {
    private final DemandeEventsRepository demandeEventsRepository;
    private final ReservationEventsService reservationEventsService;
    private final ServiceRespository serviceRespository;

    @PostMapping("/add-to-demande/{userId}/{serviceId}")
    public ResponseEntity<String> ajouterDemande(
            @PathVariable Long userId,
            @PathVariable Long serviceId) {
        try {
            reservationEventsService.ajouterDemandeEvent(userId, serviceId);
            return ResponseEntity.ok("Service ajouté à la demande avec succès !");
        } catch (ValidationExeption e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/valider")
    public ResponseEntity<?> validerReservation(
            @RequestParam Long userId,
            @RequestParam String adresse,
            @RequestParam String description,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date
            ,    @RequestParam(required = false) String codePromo )// 👈 optionnel
            {
        try {
            reservationEventsService.validerReservationEvents(userId, adresse, description, date,codePromo);
            return ResponseEntity.ok("Réservation validée avec succès !");
        } catch (ValidationExeption e) {
            // Renvoyer un objet JSON avec le message d'erreur
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            // Gérer les erreurs inattendues
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Erreur interne lors de la validation de la réservation."));
        }
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<DemandeDto>> getDemandesByUser(@PathVariable Long userId) {
        List<DemandeEvents> demandes = demandeEventsRepository.findByUserId(userId);
        List<DemandeDto> dtos = demandes.stream()
            .map(DemandeEvents::getDemandeDto)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteDemandeEvent(@RequestParam Long serviceId, @RequestParam Long userId) {
        try {
            demandeEventsRepository.findByServiceIdAndUserId(serviceId, userId)
                .ifPresentOrElse(
                    demandeEventsRepository::delete,
                    () -> { throw new ValidationExeption("Demande non trouvée pour ce service et utilisateur."); }
                );
            return ResponseEntity.ok("Service supprimé de la demande avec succès !");
        } catch (ValidationExeption e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/prestataire/{prestataireId}")
    public ResponseEntity<List<ReservationDto>> getReservationsByPrestataire(@PathVariable Long prestataireId) {
        List<ReservationDto> reservations = reservationEventsService.getReservationsByPrestataire(prestataireId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/all")
    public ResponseEntity<List<ReservationDto>> getAllReservations() {
        List<ReservationDto> reservations = reservationEventsService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    @PutMapping("/status/{reservationId}")
    public ResponseEntity<?> changeStatus(
            @PathVariable Long reservationId,
            @RequestParam("status") String status) {
        try {
            ReservationDto dto = reservationEventsService.changeOrderStatus(reservationId, status);
            return ResponseEntity.ok(dto);
        } catch (ValidationExeption e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

@GetMapping("/unavailable-dates/{serviceId}")
public ResponseEntity<List<LocalDate>> getUnavailableDates(@PathVariable Long serviceId) {
    Service service = serviceRespository.findById(serviceId)
        .orElseThrow(() -> new ValidationException("Service non trouvé"));

    List<LocalDateTime> unavailable = service.getUnavailableDateTimes();

    List<LocalDate> uniqueDates = unavailable.stream()
        .map(LocalDateTime::toLocalDate)
        .distinct()
        .toList();

    return ResponseEntity.ok(uniqueDates);
}

@GetMapping("/unavailable-hours")
public ResponseEntity<List<String>> getUnavailableHours(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    
    // Récupérer tous les services
    List<Service> services = serviceRespository.findAll();

    // Filtrer les services ayant des dates indisponibles pour la date donnée
    List<String> unavailableHours = services.stream()
            .flatMap(service -> service.getUnavailableDateTimes().stream())  // Parcours des dates dans chaque service
            .filter(dateTime -> dateTime.toLocalDate().isEqual(date))  // Filtrer par la date uniquement
            .map(dateTime -> dateTime.toLocalTime().toString().substring(0, 5))  // Récupérer l'heure en format hh:mm
            .distinct()  // Éviter les doublons d'heures
            .collect(Collectors.toList());

    return ResponseEntity.ok(unavailableHours);
}

    
    
    @PostMapping("/remplacer")
    public ResponseEntity<String> remplacerServiceDansDemande(
            @RequestParam Long userId,
            @RequestParam Long oldServiceId,
            @RequestParam Long newServiceId) {
        try {
            reservationEventsService.remplacerDemande(userId, oldServiceId, newServiceId);
            return ResponseEntity.ok("Service remplacé avec succès dans la demande !");
        } catch (ValidationExeption e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/alternatives")
    public ResponseEntity<List<Service>> getAlternatives(
            @RequestParam Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        try {
            List<Service> alternatives = reservationEventsService.getAlternativeServices(serviceId, date);
            return ResponseEntity.ok(alternatives);
        } catch (ValidationExeption e) {
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    

    // Classe interne pour structurer les réponses d'erreur
    private static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReservationEvents>> getReservationsByUser(@PathVariable Long userId) {
        List<ReservationEvents> reservations = reservationEventsService.getReservationsByUser(userId);
        return ResponseEntity.ok(reservations);
    }

    @DeleteMapping("/{reservationId}/{userId}")
    public ResponseEntity<Map<String, String>> deleteReservationEvent(
            @PathVariable Long reservationId,
            @PathVariable Long userId) {
        try {
            reservationEventsService.deleteReservationEvent(reservationId, userId);
            return ResponseEntity.ok(Map.of("message", "Réservation supprimée avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Erreur lors de la suppression : " + e.getMessage()));
        }
    }
    
}
    