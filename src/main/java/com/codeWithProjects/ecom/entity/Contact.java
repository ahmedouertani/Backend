package com.codeWithProjects.ecom.entity;

import java.util.Base64;

import com.codeWithProjects.ecom.dto.ContactDto;
import com.codeWithProjects.ecom.dto.ReviewDto;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="contact")
public class Contact {


    
    
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        
        private String nom;
    
        private String email;
    
        private String sujet;

        private String message;
    

         public ContactDto getDto() {
        ContactDto contact = new ContactDto();
        contact.setId(this.id);
        contact.setNom(this.nom);
        contact.setEmail(this.email);
        contact.setMessage(this.message);
        contact.setSujet(this.sujet);


        return contact;
    }
}