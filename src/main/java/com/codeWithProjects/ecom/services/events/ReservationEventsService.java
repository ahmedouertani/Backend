package com.codeWithProjects.ecom.services.events;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDate;
import java.util.List;

import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.entity.Service;

public interface ReservationEventsService {
    void ajouterDemandeEvent(Long userId, Long serviceId);
    ReservationEvents validerReservationEvents(Long userId, String adresse, String description, LocalDateTime dateChoisie, String codePromo);    List<ReservationDto> getReservationsByPrestataire(Long prestataireId);
    List<ReservationDto> getAllReservations();
    ReservationDto changeOrderStatus(Long reservationId, String status);
    List<ReservationDto> searchReservationsByUserName(String name);
    List<ReservationDto> searchReservationsProdByUserName(String name);
    List<Service> findAvailableServicesByCategoryAndDate(Long categoryId, LocalDateTime date);
    void remplacerDemande(Long userId, Long oldServiceId, Long newServiceId) ;
    List<com.codeWithProjects.ecom.entity.Service> getAlternativeServices(Long serviceId, LocalDateTime date);
    List<ReservationEvents> getReservationsByUser(Long userId);
    void deleteReservationEvent(Long reservationId, Long userId) ;
List<ReservationEvents> getReservationsByDate(LocalDate date);
}