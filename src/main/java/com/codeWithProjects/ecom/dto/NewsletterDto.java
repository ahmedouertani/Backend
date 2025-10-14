package com.codeWithProjects.ecom.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NewsletterDto {

    @NotBlank(message = "L'email est requis")
    @Email(message = "Email invalide")
    private String email;
}