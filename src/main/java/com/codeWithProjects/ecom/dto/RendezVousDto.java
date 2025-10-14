package com.codeWithProjects.ecom.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.codeWithProjects.ecom.enums.OrderStatus;

import lombok.Data;

@Data
public class RendezVousDto {
    private Long id;

    private String nom;
    private String email;
    private Long telephone;
    private LocalDate date;
    private LocalTime heure;
    private Long userId;
    private OrderStatus status;

}