package com.codeWithProjects.ecom.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.enums.OrderStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "reservation_events")
public class ReservationEvents {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reservationDescription;
    private LocalDateTime date;
    private String adresse;

    private String nomService;

    private Long telephone;

    @Enumerated(EnumType.ORDINAL)
    private OrderStatus orderStatus;
    private UUID trackingId;

    @Column(name = "prix")
    private Long prix;
    
    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Service service;

    public ReservationDto getResevationDto() {
        ReservationDto orderDto = new ReservationDto();
        orderDto.setId(id);
        orderDto.setReservationDescription(reservationDescription);
        orderDto.setAdresse(adresse);
        orderDto.setServiceId(service != null ? service.getId() : null);
        orderDto.setTrackingId(trackingId);
        orderDto.setDate(date);
        orderDto.setOrderStatus(orderStatus);
        orderDto.setUserName(user != null ? user.getNom() : null);
        orderDto.setPrix(prix);
        orderDto.setNomService(service != null ? service.getNom() : null);
        orderDto.setTelephone(user != null ? user.getTelephone() : null);

        return orderDto;
    }
}