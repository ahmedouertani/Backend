package com.codeWithProjects.ecom.dto;

import lombok.Data;

@Data
public class ReviewDto {
    private Long id;
    private int rating;
    private String description;
    private Long userId;
    private Long serviceId;
    private String img; // Base64 encoded image
    private String returnedImg; // pour afficher l'image base64
    private String userName; // à ajouter
    private Long reservationEventId;
    private Long reservationProdId;


}