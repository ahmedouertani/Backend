package com.codeWithProjects.ecom.services.events;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.chrono.ChronoLocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.RendezVousDto;
import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.entity.Copon;
import com.codeWithProjects.ecom.entity.DemandeEvents;
import com.codeWithProjects.ecom.entity.RendezVous;
import com.codeWithProjects.ecom.entity.Reservation;
import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.exeptions.ValidationExeption;
import com.codeWithProjects.ecom.repository.CoponRepository;
import com.codeWithProjects.ecom.repository.DemandeEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;
import com.codeWithProjects.ecom.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class ReservationEventsServiceImpl implements ReservationEventsService {

    private final DemandeEventsRepository demandeEventsRepository;
    private final ReservationEventsRepository reservationEventsRepository;
    private final UserRepository userRepository;
    private final ServiceRespository serviceRepository;
    private final ReservationRepository reservationRepository;
    private final CoponRepository coponRepository;

    private static final Logger logger = LoggerFactory.getLogger(ReservationEventsServiceImpl.class);

    @Override
    public void ajouterDemandeEvent(Long userId, Long serviceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationExeption("Utilisateur non trouvé"));
        com.codeWithProjects.ecom.entity.Service newService = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ValidationExeption("Service non trouvé"));

        if (!"events".equalsIgnoreCase(newService.getAfficherDans())) {
            throw new ValidationExeption("Service non valide pour la section Events");
        }

        List<DemandeEvents> demandes = demandeEventsRepository.findByUserId(userId);

        for (DemandeEvents d : demandes) {
            if (d.getService().getCategory() != null && newService.getCategory() != null &&
                d.getService().getCategory().getId().equals(newService.getCategory().getId())) {
                demandeEventsRepository.delete(d);
            }
        }

        DemandeEvents demande = new DemandeEvents();
        demande.setUser(user);
        demande.setService(newService);
        if (newService.getImg() != null) {
            demande.setImage(Base64.getEncoder().encodeToString(newService.getImg()));
        }
        demandeEventsRepository.save(demande);
    }

    @Override
    public ReservationEvents validerReservationEvents(Long userId, String adresse, String description, LocalDateTime dateChoisie, String codePromo) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationExeption("Utilisateur non trouvé"));
    
        List<DemandeEvents> demandes = demandeEventsRepository.findByUserId(userId);
    
        if (demandes.isEmpty()) {
            throw new ValidationExeption("Aucun service à réserver pour l'utilisateur ID : " + userId);
        }
    
        StringBuilder servicesIndisponibles = new StringBuilder();
        List<Long> unavailableServiceIds = new ArrayList<>();
    
        for (DemandeEvents d : demandes) {
            com.codeWithProjects.ecom.entity.Service service = d.getService();
            List<LocalDateTime> unavailableTimes = service.getUnavailableDateTimes();
    
            if (unavailableTimes != null) {
                boolean isSameDateTime = unavailableTimes.stream().anyMatch(dt ->
                    dt.getYear() == dateChoisie.getYear() &&
                    dt.getMonth() == dateChoisie.getMonth() &&
                    dt.getDayOfMonth() == dateChoisie.getDayOfMonth() &&
                    dt.getHour() == dateChoisie.getHour() &&
                    dt.getMinute() == dateChoisie.getMinute()
                );
    
                if (isSameDateTime) {
                    servicesIndisponibles
                        .append("Le service ")
                        .append(service.getNom())
                        .append(" est réservé à cette heure (")
                        .append(dateChoisie)
                        .append("). ");
                    unavailableServiceIds.add(service.getId());
                }
            }
        }
    
        if (!servicesIndisponibles.isEmpty()) {
            throw new ValidationExeption(servicesIndisponibles.toString() +
                "Veuillez remplacer par un service alternatif de la même catégorie.");
        }
    
        // ✅ Vérifier le code promo s'il est fourni
        double totalPrix = demandes.stream().mapToDouble(d -> d.getService().getPrix()).sum();
        Copon coponApplique = null;
    
        if (codePromo != null && !codePromo.trim().isEmpty()) {
            Optional<Copon> optionalCopon = coponRepository.findByCode(codePromo.trim());
            if (optionalCopon.isPresent()) {
                Copon copon = optionalCopon.get();
    
                // ⚠️ Vérifier expiration
                Date expirationDate = copon.getExpirationDate();
                if (expirationDate != null && dateChoisie.isAfter(expirationDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())) {
                    throw new ValidationExeption("❌ Code promo expiré.");
                }
    
                if (totalPrix >= copon.getMontantReservationExiges()) {
                    coponApplique = copon;
                } else {
                    throw new ValidationExeption("❌ Code promo invalide : le total est de " + totalPrix + " TND. Minimum requis : " + copon.getMontantReservationExiges() + " TND.");
                }
            } else {
                throw new ValidationExeption("❌ Code promo introuvable.");
            }
        }
    
        ReservationEvents lastSaved = null;
    
        for (DemandeEvents d : demandes) {
            ReservationEvents reservation = new ReservationEvents();
            com.codeWithProjects.ecom.entity.Service fullService = serviceRepository.findById(d.getService().getId())
                .orElseThrow(() -> new ValidationExeption("Service non trouvé"));
    
            if (fullService.getUnavailableDateTimes() == null) {
                fullService.setUnavailableDateTimes(new ArrayList<>());
            }
            fullService.getUnavailableDateTimes().add(dateChoisie);
            serviceRepository.save(fullService);
    
            Long prixInitial = fullService.getPrix();
            Long prixFinal = prixInitial;
            
            if (coponApplique != null) {
                double reduction = prixInitial * (coponApplique.getDiscount() / 100.0);
                prixFinal = Math.round(prixInitial - reduction);
            }
    
            reservation.setUser(user);
            reservation.setDate(dateChoisie);
            reservation.setTrackingId(UUID.randomUUID());
            reservation.setOrderStatus(OrderStatus.ENATTENTE);
            reservation.setAdresse(adresse);
            reservation.setReservationDescription(description);
            reservation.setPrix(prixFinal);
            reservation.setService(fullService);
            reservation.setTelephone(user.getTelephone());

    
            lastSaved = reservationEventsRepository.save(reservation);
        }
    
        demandeEventsRepository.deleteAll(demandes);
    
        return lastSaved;
    }

    
    @Override
    public List<ReservationDto> getReservationsByPrestataire(Long prestataireId) {
        List<ReservationEvents> reservations = reservationEventsRepository.findAll().stream()
            .filter(r -> r.getService() != null
                      && r.getService().getPrestataire() != null
                      && prestataireId != null
                      && r.getService().getPrestataire().getId()==(prestataireId)) // Correction ici
            .collect(Collectors.toList());

        return reservations.stream()
            .map(ReservationEvents::getResevationDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<ReservationDto> getAllReservations() {
        List<ReservationEvents> reservationList = reservationEventsRepository.findAll();
        return reservationList.stream()
            .map(ReservationEvents::getResevationDto)
            .collect(Collectors.toList());
    }
    @Override
    public ReservationDto changeOrderStatus(Long reservationId, String status) {
        Optional<ReservationEvents> optionalOrder = reservationEventsRepository.findById(reservationId);
        if (optionalOrder.isEmpty()) {
            throw new ValidationExeption("Réservation non trouvée pour l'ID : " + reservationId);
        }
    
        ReservationEvents order = optionalOrder.get();
    
        com.codeWithProjects.ecom.entity.Service service = order.getService();
    
        // 1. Mise à jour du statut
        switch (status.toUpperCase()) {
            case "ANNULLEE":
                order.setOrderStatus(OrderStatus.ANNULLEE);
                break;
            case "ACCEPTEE":
                order.setOrderStatus(OrderStatus.ACCEPTER);
                break;
            case "ENATTENTE":
                order.setOrderStatus(OrderStatus.ENATTENTE);
                break;
            default:
                throw new ValidationExeption("Valeur de statut invalide : " + status);
        }
    
        ReservationEvents saved = reservationEventsRepository.save(order);
    
        // ✅ Si statut est ACCEPTER → ajouter la date à l'indisponibilité
        if (saved.getOrderStatus() == OrderStatus.ACCEPTER) {
            if (service != null) {
                List<LocalDateTime> indispos = service.getUnavailableDateTimes();
                if (indispos == null) {
                    indispos = new ArrayList<>();
                }
                if (!indispos.contains(saved.getDate())) {
                    indispos.add(saved.getDate());
                    service.setUnavailableDateTimes(indispos);
                    serviceRepository.save(service);
                    System.out.println("📌 Date ajoutée à l'indisponibilité pour service ID: " + service.getId());
                }
            }
        }
    
        // ✅ Si statut est ANNULLEE → supprimer la date d’indisponibilité
        if (saved.getOrderStatus() == OrderStatus.ANNULLEE) {
            if (service != null && service.getUnavailableDateTimes() != null) {
                List<LocalDateTime> updatedDates = service.getUnavailableDateTimes()
                    .stream()
                    .filter(date -> !date.truncatedTo(ChronoUnit.HOURS)
                        .equals(saved.getDate().truncatedTo(ChronoUnit.HOURS)))
                    .collect(Collectors.toList());
    
                service.setUnavailableDateTimes(updatedDates);
                serviceRepository.save(service);
    
                System.out.println("✅ Date supprimée des indisponibilités pour le service ID: " + service.getId());
            }
    
            // 🔁 Vérifier si une promo avait été appliquée → recalcul
            User user = saved.getUser();
            List<ReservationEvents> reservationsValides = reservationEventsRepository.findByUserIdAndOrderStatus(user.getId(), OrderStatus.ACCEPTER);
    
            Long totalPrix = reservationsValides.stream()
                .mapToLong(ReservationEvents::getPrix)
                .sum();
    
            List<Copon> allCopons = coponRepository.findAll();
            boolean promoEncoreApplicable = false;
            Copon coponUtilise = null;
    
            for (Copon copon : allCopons) {
                if (totalPrix >= copon.getMontantReservationExiges()) {
                    promoEncoreApplicable = true;
                    coponUtilise = copon;
                    break;
                }
            }
    
            // ❌ Si promo n'est plus applicable → rétablir les prix d'origine
            if (!promoEncoreApplicable && coponUtilise != null) {
                for (ReservationEvents r : reservationsValides) {
                    com.codeWithProjects.ecom.entity.Service originalService = r.getService();
                    if (originalService != null) {
                        r.setPrix(originalService.getPrix());
                        reservationEventsRepository.save(r);
                    }
                }
                System.out.println("🎯 Promo désactivée car total < seuil. Prix restaurés.");
            }
        }
    
        return saved.getResevationDto();
    }
    @Override
    public List<ReservationDto> searchReservationsByUserName(String name) {
        List<ReservationEvents> reservations = reservationEventsRepository.searchReservationsByUserName(name);
        return reservations.stream()
            .map(ReservationEvents::getResevationDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<ReservationDto> searchReservationsProdByUserName(String name) {
        List<Reservation> reservations = reservationRepository.searchReservationsPordByUserName(name);
        return reservations.stream()
            .map(Reservation::getResevationDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<com.codeWithProjects.ecom.entity.Service> findAvailableServicesByCategoryAndDate(Long categoryId, LocalDateTime date) {
        List<com.codeWithProjects.ecom.entity.Service> services = serviceRepository.findByCategoryIdAndAfficherDans(categoryId, "events");
        return services.stream()
            .filter(service -> {
                List<LocalDateTime> unavailableTimes = service.getUnavailableDateTimes();
                boolean isTimeAvailable = unavailableTimes == null || !unavailableTimes.contains(date);
                boolean isDayAvailable = unavailableTimes == null || unavailableTimes.stream()
                    .noneMatch(time -> time.toLocalDate().equals(date.toLocalDate()));
                return isTimeAvailable && isDayAvailable;
            })
            .collect(Collectors.toList());
    }

    @Override
    public void remplacerDemande(Long userId, Long oldServiceId, Long newServiceId) {
        demandeEventsRepository.findByServiceIdAndUserId(oldServiceId, userId)
            .ifPresent(demandeEventsRepository::delete);
        ajouterDemandeEvent(userId, newServiceId);
    }

    @Override
    public List<com.codeWithProjects.ecom.entity.Service> getAlternativeServices(Long serviceId, LocalDateTime date) {
        logger.info("🔍 Requête d'alternatives pour serviceId: {}, date: {}", serviceId, date);
    
        // Récupération du service original
        com.codeWithProjects.ecom.entity.Service originalService = serviceRepository.findById(serviceId)
            .orElseThrow(() -> new ValidationExeption("Service non trouvé"));
    
        Long categoryId = originalService.getCategory() != null ? originalService.getCategory().getId() : null;
        if (categoryId == null) {
            throw new ValidationExeption("❌ Le service n'a pas de catégorie associée.");
        }
    
        // Récupération des services de la même catégorie "events"
        List<com.codeWithProjects.ecom.entity.Service> candidats = serviceRepository.findByCategoryIdAndAfficherDans(categoryId, "events");
        logger.info("📦 Services candidats trouvés dans la même catégorie : {}", candidats.size());
    
        // Filtrage des services disponibles à la date donnée (hors service original)
        List<com.codeWithProjects.ecom.entity.Service> alternatives = candidats.stream()
            .filter(service -> !service.getId().equals(serviceId))
            .filter(service -> {
                List<LocalDateTime> unavailable = service.getUnavailableDateTimes();
                boolean disponible = unavailable == null || unavailable.isEmpty() ||
                    unavailable.stream().noneMatch(unavailableDate ->
                        unavailableDate.truncatedTo(java.time.temporal.ChronoUnit.MINUTES)
                            .isEqual(date.truncatedTo(java.time.temporal.ChronoUnit.MINUTES))
                    );
                logger.info("🔎 Service {} est {} à {}", service.getNom(), (disponible ? "DISPONIBLE" : "INDISPONIBLE"), date);
                return disponible;
            })
            .collect(Collectors.toList());
    
        logger.info("✅ Alternatives disponibles : {}", alternatives.size());
        alternatives.forEach(alt -> logger.info(" - {}", alt.getNom()));
    
        return alternatives;
    }
    
    
@Override
public List<ReservationEvents> getReservationsByUser(Long userId) {
    List<ReservationEvents> reservations = reservationEventsRepository.findAllByUserId(userId);

    return reservations.stream().map(res -> {
        ReservationEvents dto = new ReservationEvents();
        dto.setId(res.getId());
        dto.setTrackingId(res.getTrackingId());
        dto.setAdresse(res.getAdresse());
        dto.setDate(res.getDate());
        dto.setOrderStatus(res.getOrderStatus());
        dto.setReservationDescription(res.getReservationDescription());
        dto.setTelephone(res.getTelephone());

        dto.setPrix(res.getService().getPrix()); // ← assure-toi que `getPrix()` existe !
        dto.setNomService(res.getService().getNom());
        return dto;
    }).collect(Collectors.toList());
}
@Transactional
public void deleteReservationEvent(Long reservationId, Long userId) {
    if (reservationId == null || userId == null) {
        throw new RuntimeException("Les identifiants ne peuvent pas être nuls");
    }

    ReservationEvents reservation = reservationEventsRepository.findById(reservationId)
        .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

    if (reservation.getUser() == null || reservation.getUser().getId() != userId) {
        throw new RuntimeException("Cette réservation ne vous appartient pas");
    }

    // ✅ Supprimer la date de unavailableDateTimes du service associé
    com.codeWithProjects.ecom.entity.Service service = reservation.getService();
    if (service != null && service.getUnavailableDateTimes() != null) {
        List<LocalDateTime> updatedDates = service.getUnavailableDateTimes().stream()
            .filter(date -> !date.truncatedTo(ChronoUnit.HOURS)
                .equals(reservation.getDate().truncatedTo(ChronoUnit.HOURS))) // Comparaison heure précise
            .collect(Collectors.toList());
        service.setUnavailableDateTimes(updatedDates);
        serviceRepository.save(service);
        System.out.println("🧹 Date supprimée de l'indisponibilité pour service ID: " + service.getId());
    }

    // ✅ Supprimer la réservation après avoir mis à jour le service
    reservationEventsRepository.delete(reservation);

    // Vérification optionnelle que la suppression a bien eu lieu
    if (reservationEventsRepository.existsById(reservationId)) {
        throw new RuntimeException("Erreur : la réservation n'a pas été supprimée");
    }
}


@Override
public List<ReservationEvents> getReservationsByDate(LocalDate date) {
    return reservationEventsRepository.findAll().stream()
            .filter(r -> r.getOrderStatus() == OrderStatus.ACCEPTER || r.getOrderStatus() == OrderStatus.ENATTENTE)
            .filter(r -> r.getDate().toLocalDate().isEqual(date))
            .collect(Collectors.toList());
}


}