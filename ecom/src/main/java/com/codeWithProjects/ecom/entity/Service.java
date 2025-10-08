package com.codeWithProjects.ecom.entity;

import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.enums.ServiceStatus;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Entity
@Data
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String description;
    private Long prix;
    private String afficherDans;

    @ManyToOne
    private Category category;

    @ManyToOne
    private User prestataire;


    
    @ElementCollection
    private List<LocalDateTime> unavailableDateTimes;
    
    private String iconClass;

    @Lob
    private byte[] img;
@Enumerated(EnumType.STRING)
private ServiceStatus status = ServiceStatus.ACTIF;

    public ServiceDto getDto() {
        ServiceDto dto = new ServiceDto();
        dto.setId(id);
        dto.setNom(nom);
        dto.setDescription(description);
        dto.setPrix(prix);
        dto.setAfficherDans(afficherDans);
        dto.setCategoryId(category != null ? category.getId() : null);
        dto.setCategoryName(category != null ? category.getName() : null); // Ajoutez cet
        dto.setPrestataireId(prestataire != null ? prestataire.getId() : null);
        dto.setUnavailableDateTimes(unavailableDateTimes);

        if (img != null) {
            dto.setByteImg(img);
            dto.setBase64Img(Base64.getEncoder().encodeToString(img)); // Conversion en base64
        }
        dto.setStatus(status); // dans getDto()

        return dto;
    }
}