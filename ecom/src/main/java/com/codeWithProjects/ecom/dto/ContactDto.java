package com.codeWithProjects.ecom.dto;

import lombok.Data;

@Data
public class ContactDto {
    private Long id;
        
    private String nom;

    private String email;

    private String sujet;

    private String message;
}
