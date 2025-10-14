package com.codeWithProjects.ecom.dto;

import java.util.List;

import lombok.Data;

@Data
public class ServiceDetailsDto {

    private ServiceDto serviceDto;

    private List<ReviewDto> reviewDtoList;

}
