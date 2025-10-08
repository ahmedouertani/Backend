package com.codeWithProjects.ecom.dto;

import lombok.Data;

@Data
public class SingupRequest {
private String email;
private String motdepasse;
private String nom;
private Long telephone;

private String sexe;
private String adresse;
private String matriculefiscale;



}
