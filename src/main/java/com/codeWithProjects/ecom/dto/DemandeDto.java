package com.codeWithProjects.ecom.dto;

import lombok.Data;

@Data
public class DemandeDto {
    
    private Long id;

    private Long serviceId;

    private Long prix;
    private String serviceDescription; // Ajoute ça ✅
    private String categoryName;
    private String serviceName;

    private String returnedImg;

    private Long userId;
    private String byteImg; // Added for base64 image
}
