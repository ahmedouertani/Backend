package com.codeWithProjects.ecom.entity;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.codeWithProjects.ecom.dto.DemandeDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class Demande {

  
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Service service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;


    // @ManyToOne(fetch = FetchType.LAZY)
    //  @JoinColumn(name = "order_id", nullable = true)

    //  private Order order;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String image;

    public DemandeDto getDemandeDto(){
        DemandeDto demandeDto = new DemandeDto();
        demandeDto.setId(id);
        demandeDto.setServiceId(service.getId());
        demandeDto.setUserId(user.getId());
        demandeDto.setServiceName(service.getNom());
        demandeDto.setReturnedImg(image);  // Set Base64 image string
        demandeDto.setServiceDescription(this.service.getDescription());  // ✅ Important !
        demandeDto.setCategoryName(this.service.getCategory().getName()); 
        return demandeDto;
    }
}