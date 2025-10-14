package com.codeWithProjects.ecom.services.customer;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.ServiceDetailsDto;
import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.Review;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.repository.ReviewRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerProductServiceImpl implements CustomerProductService {


    final ServiceRespository serviceRespository;

    
    private final ReviewRepository reviewRepository;
public List<ServiceDto> getAllServices() {
    List<com.codeWithProjects.ecom.entity.Service> services = serviceRespository.findAll();

    return services.stream()
            .filter(s -> s.getStatus() == ServiceStatus.ACTIF) // ✅ filtre par statut ACTIF
            .map(com.codeWithProjects.ecom.entity.Service::getDto)
            .collect(Collectors.toList());
}



public List<ServiceDto> searchProductByTitle(String name) {
    List<com.codeWithProjects.ecom.entity.Service> products = serviceRespository.findAllByNomContaining(name);

    return products.stream()
            .filter(p -> p.getStatus() == ServiceStatus.ACTIF) // ✅ filtre actif
            .map(com.codeWithProjects.ecom.entity.Service::getDto)
            .collect(Collectors.toList());
}


public ServiceDetailsDto getServiceDetailById(Long serviceId){
    Optional<com.codeWithProjects.ecom.entity.Service> optionalProduct= serviceRespository.findById(serviceId);
    if(optionalProduct.isPresent()){

        List<Review> reviewList= reviewRepository.findAllByServiceId(serviceId);
        
        ServiceDetailsDto serviceDetailsDto=new ServiceDetailsDto();
        serviceDetailsDto.setServiceDto(optionalProduct.get().getDto());
        serviceDetailsDto.setReviewDtoList(reviewList.stream().map(Review::getDto).collect((Collectors.toList())));

        return serviceDetailsDto;
    }
    return null;
}
   
@Override
public List<ServiceDto> searchServicesByKeywordOrDate(String keyword) {
    List<com.codeWithProjects.ecom.entity.Service> allEvents = serviceRespository.findAll()
            .stream()
            .filter(s -> "events".equalsIgnoreCase(s.getAfficherDans()))
            .collect(Collectors.toList());

    try {
        LocalDate date = LocalDate.parse(keyword);
        return allEvents.stream()
                .filter(s -> s.getUnavailableDateTimes() == null || s.getUnavailableDateTimes().stream()
                        .noneMatch(dt -> dt.toLocalDate().equals(date)))
                .map(com.codeWithProjects.ecom.entity.Service::getDto)
                .collect(Collectors.toList());

    } catch (DateTimeParseException e) {
        return allEvents.stream()
                .filter(s -> s.getNom().toLowerCase().contains(keyword.toLowerCase()) ||
                             s.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .map(com.codeWithProjects.ecom.entity.Service::getDto)
                .collect(Collectors.toList());
    }
}

}
