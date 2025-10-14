package com.codeWithProjects.ecom.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.beans.factory.annotation.Autowired;

import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.repository.ServiceRespository;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reservationDescription;
private LocalDateTime date;
    private String adresse;
    
    @Enumerated(EnumType.ORDINAL)
    private OrderStatus orderStatus;


    private UUID trackingId;

    private Long telephone;

 @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Service service;
  
    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;


    @Autowired
private transient ServiceRespository serviceRespository; // si ce n'est pas déjà injecté

    // @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    // private List<CartItems> cartItems = new ArrayList<>();
    

    public ReservationDto getResevationDto() {

        ReservationDto orderDto = new ReservationDto();
        
        orderDto.setId(id);
        orderDto.setReservationDescription(reservationDescription);
        orderDto.setAdresse(adresse);
        orderDto.setTrackingId(trackingId);
    
        orderDto.setDate(date != null ? date : null);

        orderDto.setOrderStatus(orderStatus);
        orderDto.setUserName(user != null ? user.getNom() : null);
        orderDto.setTelephone(user.getTelephone());

if(service != null){
    orderDto.setServiceId(service.getId());
    orderDto.setNomService(service.getNom());
}
    
        return orderDto;
    }
    }