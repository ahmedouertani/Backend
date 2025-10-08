package com.codeWithProjects.ecom.entity;

import com.codeWithProjects.ecom.enums.ServiceStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class ServiceMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Service service;

    @Lob
    private byte[] media;

    private String type; // "IMAGE" ou "VIDEO"
    @Enumerated(EnumType.STRING)
private ServiceStatus status = ServiceStatus.ACTIF; // valeur par défaut

}