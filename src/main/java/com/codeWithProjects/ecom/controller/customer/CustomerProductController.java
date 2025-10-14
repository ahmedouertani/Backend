package com.codeWithProjects.ecom.controller.customer;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.ServiceDetailsDto;
import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.ServiceMedia;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.repository.ServiceMediaRepository;
import com.codeWithProjects.ecom.services.customer.CustomerProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerProductController {
    private final CustomerProductService customerProductService;
    private final ServiceMediaRepository serviceMediaRepository;

        @GetMapping("/services")
    public ResponseEntity<List<ServiceDto>> getAllProducts() {
        List<ServiceDto> serviceDtos = customerProductService.getAllServices();
        return ResponseEntity.ok(serviceDtos);
    }

    @GetMapping("/search/{name}")
public ResponseEntity<List<ServiceDto>> getAllProductByName(@PathVariable String name) {
    // Nettoyer les caractères spéciaux
    name = name.replaceAll("[\\n\\r]+", "").trim(); // Retirer les retours à la ligne et espaces inutiles
    name = name.replaceAll("[^\\x00-\\x7F]", ""); // Enlever tout caractère non ASCII (si nécessaire)

    // Affichez le nom nettoyé pour vérifier
    System.out.println("Nom après nettoyage : " + name);

    List<ServiceDto> serviceDtos = customerProductService.searchProductByTitle(name);
    return ResponseEntity.ok(serviceDtos);
}

@GetMapping("/service/{serviceId}")
public ResponseEntity<ServiceDetailsDto> getProductDetailsById(@PathVariable Long productId){
    ServiceDetailsDto serviceDetailsDto = customerProductService.getServiceDetailById(productId);
if (serviceDetailsDto == null) {
    return ResponseEntity.notFound().build();
}

return ResponseEntity.ok(serviceDetailsDto);
}
@GetMapping("/service/events/search")
public ResponseEntity<List<ServiceDto>> searchEventServices(@RequestParam("keyword") String keyword) {
    return ResponseEntity.ok(customerProductService.searchServicesByKeywordOrDate(keyword));
}

@GetMapping("/service/{serviceId}/medias")
public ResponseEntity<?> getActiveMedias(@PathVariable Long serviceId) {
    List<ServiceMedia> medias = serviceMediaRepository.findByServiceIdAndStatus(serviceId, ServiceStatus.ACTIF);

    List<Map<String, String>> response = medias.stream().map(media -> {
        Map<String, String> item = new HashMap<>();
        item.put("id", String.valueOf(media.getId()));
        item.put("type", media.getType());
        item.put("base64", Base64.getEncoder().encodeToString(media.getMedia()));
        return item;
    }).toList();

    return ResponseEntity.ok(response);
}

}
