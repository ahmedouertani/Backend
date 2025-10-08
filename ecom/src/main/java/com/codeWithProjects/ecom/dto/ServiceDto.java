package com.codeWithProjects.ecom.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

import com.codeWithProjects.ecom.enums.ServiceStatus;

@Data
public class ServiceDto {
    private Long id;
    private String nom;
    private String description;
    private Long prix;
    private String afficherDans;
    private Long categoryId;
    private String categoryName;
private ServiceStatus status;

    private Long prestataireId;
    private List<LocalDateTime> unavailableDateTimes;
    private String base64Img;
    private byte[] byteImg;
    private byte[] returnedImg;}