package com.codeWithProjects.ecom.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import com.codeWithProjects.ecom.enums.OrderStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
@Data
@Entity
public class RendezVous {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String email;
    private Long telephone;

    private LocalDate date;
    private LocalTime heure;

     @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @ManyToOne
    private User user; // Nullable si non authentifié
}