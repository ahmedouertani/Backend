package com.codeWithProjects.ecom.services.customer;

import java.time.LocalDate;
import java.util.List;

import com.codeWithProjects.ecom.dto.ServiceDetailsDto;
import com.codeWithProjects.ecom.dto.ServiceDto;


public interface CustomerProductService {

    List<ServiceDto> searchProductByTitle(String title);



    List<ServiceDto> getAllServices();

     ServiceDetailsDto getServiceDetailById(Long serviceId);
     List<ServiceDto> searchServicesByKeywordOrDate(String keyword);
}
