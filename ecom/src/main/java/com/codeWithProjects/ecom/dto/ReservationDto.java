package com.codeWithProjects.ecom.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;


import com.codeWithProjects.ecom.enums.OrderStatus;


import lombok.Data;

@Data
public class ReservationDto {

    
    
    private Long id;

    private String reservationDescription;

private LocalDateTime date;

    private String adresse;

    private Long serviceId;

    private OrderStatus orderStatus;

    private Long prix;

    private UUID trackingId;

    private String nomService;

    private String userName;

    private String produitsCommandes;

    private List<DemandeDto> demande;

    private String coponName;

    private Long telephone;

}
