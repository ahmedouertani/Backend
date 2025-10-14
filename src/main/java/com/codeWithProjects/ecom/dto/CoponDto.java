package com.codeWithProjects.ecom.dto;

import java.util.Date;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.codeWithProjects.ecom.enums.ServiceStatus;

import lombok.Data;


@Data
public class CoponDto {


    private Long id;
    
    private String name;

    private String code;

    private Long discount;

    private Date expirationDate;

    private String description;

    private byte[] byteImg;

    private Long montantReservationExiges;

    private MultipartFile img;       // 👈 pour upload
    private String base64Img;    

    private ServiceStatus status;

}
