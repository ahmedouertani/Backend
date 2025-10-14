package com.codeWithProjects.ecom.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "collabs")
public class Collab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    @Column(columnDefinition = "LONGTEXT")

    
    private String logo;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String description;

    @ElementCollection
    @CollectionTable(name = "collab_gallery", joinColumns = @JoinColumn(name = "collab_id"))
    @Column(name = "media",columnDefinition = "LONGTEXT")
    private List<String> gallery;
    // Constructors
    public Collab() {}

    public Collab(String nom, String logo, String description, List<String> gallery) {
        this.nom = nom;
        this.logo = logo;
        this.description = description;
        this.gallery = gallery;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getGallery() { return gallery; }
    public void setGallery(List<String> gallery) { this.gallery = gallery; }
}
