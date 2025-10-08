package com.codeWithProjects.ecom.services.admin.adminproduct;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.enums.ServiceStatus;

public interface AdminProductService {


    List<ServiceDto> getAllProducts();

    List<ServiceDto> getAllProductByName(String name);

    boolean deleteProduct(Long id);

    ServiceDto getProductById(Long serviceId);
    List<ServiceDto> searchServices(String name, Long minPrice, Long maxPrice, List<LocalDateTime> unavailableDateTimes);
    List<ServiceDto> getServicesByAffichage(String afficherDans);
    ServiceDto addProductProd(ServiceDto dto, MultipartFile imgFile) throws IOException;
    ServiceDto addProductEvents(ServiceDto dto, MultipartFile imgFile) throws IOException;
    ServiceDto updateProductProd(Long id, ServiceDto dto, MultipartFile imgFile) throws IOException;
    ServiceDto updateProductEvents(Long id, ServiceDto dto, MultipartFile imgFile) throws IOException;
 void updatePrestataireAvailability(Long prestataireId, List<LocalDateTime> dates);
 List<Service> findByPrestataireId(Long prestataireId);
 List<ServiceDto> getServicesByCategory(Long categoryId) ;
boolean updateStatus(Long id, ServiceStatus status);
List<ServiceDto> searchServices(String name, Long minPrice, Long maxPrice, LocalDateTime date);
List<ServiceDto> findAvailableServices(String filterType, String name, LocalDateTime date, Long minPrice, Long maxPrice);
}
