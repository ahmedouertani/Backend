package com.codeWithProjects.ecom.entity;

import java.util.Base64;
import java.util.Date;

import com.codeWithProjects.ecom.dto.CoponDto;
import com.codeWithProjects.ecom.enums.ServiceStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="copons")
public class Copon {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;

    private String code;

    private Long discount;

    private Date expirationDate;

    private String description;

    private Long montantReservationExiges;
@Enumerated(EnumType.STRING)
private ServiceStatus status = ServiceStatus.ACTIF;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] img;

    public CoponDto getDto() {
        CoponDto dto = new CoponDto();
        dto.setId(id);
        dto.setName(name);
        dto.setCode(code);
        dto.setDiscount(discount);
        dto.setByteImg(img);
        dto.setExpirationDate(expirationDate);
        dto.setDescription(description);
    
        if (img != null) {
            dto.setBase64Img(Base64.getEncoder().encodeToString(img));
        }
        dto.setMontantReservationExiges(montantReservationExiges);
        dto.setStatus(status);

        return dto;
    }
    }