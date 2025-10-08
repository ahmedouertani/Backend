package com.codeWithProjects.ecom.dto;

import lombok.Data;

@Data
public class PlaceOrderDto {


    private Long userId;

    private String adresse;

    private String reservationDescription;
}
