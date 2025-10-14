package com.codeWithProjects.ecom.dto;

import java.util.Base64;

import com.codeWithProjects.ecom.enums.CompteStatus;
import com.codeWithProjects.ecom.enums.UserRole;

import lombok.Data;

@Data
public class UserDto {
    private long id;

    private String nom;

    private String email;

    private Long telephone;
    
    private String sexe;

    private String adresse;

    private String matriculefiscale;

    private UserRole role;

    private byte[] img;

    public String getImgBase64() {
        if (this.img != null) {
            return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(this.img);
        }
        return null;
    }    
    private CompteStatus compteStatus;
    }


