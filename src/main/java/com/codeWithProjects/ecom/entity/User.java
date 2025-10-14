package com.codeWithProjects.ecom.entity;
import com.codeWithProjects.ecom.enums.CompteStatus;
import com.codeWithProjects.ecom.enums.UserRole;

import jakarta.persistence.*;
import lombok.Data;;import java.util.List;

@Entity
@Data
@Table(name = "users")
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String nom;

    private String email;

    private Long telephone;
    
    private String sexe;

    private String adresse;

    private String matriculefiscale;

    @Lob
    @Column(columnDefinition = "longblob") 
    private byte[] img;
    
    private String motdepasse;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<Post> posts;
    

    
    
    
    @Enumerated(EnumType.ORDINAL)
    private UserRole role;
    
@Enumerated(EnumType.STRING)
@Column(name = "compte_status")
private CompteStatus compteStatus = CompteStatus.DEBLOQUE;


}
