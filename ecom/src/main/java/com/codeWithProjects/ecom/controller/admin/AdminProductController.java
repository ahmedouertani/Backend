package com.codeWithProjects.ecom.controller.admin;

import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.services.admin.adminproduct.AdminProductService;
import com.codeWithProjects.ecom.services.customer.review.ReviewService;
import com.codeWithProjects.ecom.services.events.ReservationEventsService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminProductController {

    @Autowired
    private AdminProductService adminProductService;
    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ReservationEventsService reservationEventsService;

    // Ajouter un produit
    @PostMapping("/service/prod")
    public ResponseEntity<ServiceDto> addProd(@RequestParam("categoryId") Long categoryId,
                                             @RequestParam("name") String name,
                                             @RequestParam("description") String description,

                                             @RequestParam(value = "img", required = false) MultipartFile imgFile) throws IOException {
        System.out.println("Adding product: " + name);
        ServiceDto dto = new ServiceDto();
        dto.setCategoryId(categoryId);
        dto.setNom(name);
        dto.setDescription(description);
        dto.setAfficherDans("prod");

        ServiceDto savedDto = adminProductService.addProductProd(dto, imgFile);
        return ResponseEntity.ok(savedDto);
    }
    @GetMapping("/available")
    public List<ServiceDto> getAvailableServices(
            @RequestParam(required = false) String filterType,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice) {
        return adminProductService.findAvailableServices(filterType, name, date, minPrice, maxPrice);
    }
    @DeleteMapping("supprime/{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId) {
        try {
            reviewService.deleteReviewById(reviewId);
            return ResponseEntity.ok("Avis supprimé avec succès");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    
    @GetMapping("/search")
    public ResponseEntity<List<ServiceDto>> searchServices(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) List<LocalDateTime> unavailableDateTimes
    ) {
        System.out.println("Requête recherche avec params:");
        System.out.println("Nom: " + name);
        System.out.println("Prix min: " + minPrice);
        System.out.println("Prix max: " + maxPrice);
        System.out.println("Dates indisponibles: " + unavailableDateTimes);

        List<ServiceDto> results = adminProductService.searchServices(name, minPrice, maxPrice, unavailableDateTimes);

        System.out.println("Nombre de services trouvés: " + results.size());

        return ResponseEntity.ok(results);
    }

    // Ajouter un événement
    @PostMapping("/service/events")
    public ResponseEntity<ServiceDto> addEvents(@RequestParam("categoryId") Long categoryId,
                                               @RequestParam("name") String name,
                                               @RequestParam("description") String description,
                                               @RequestParam("prix") Long prix,
                                               @RequestParam("prestataireId") Long prestataireId,

                                               @RequestParam(value = "unavailableDates", required = false) String unavailableDatesJson,
                                               @RequestParam(value = "img", required = false) MultipartFile imgFile) throws IOException {
        System.out.println("Adding event: " + name + ", prix: " + prix + ", prestataireId: " + prestataireId);
        System.out.println("Unavailable dates JSON: " + unavailableDatesJson);

        ObjectMapper mapper = new ObjectMapper();
        List<LocalDateTime> dates = new ArrayList<>();

        if (unavailableDatesJson != null && !unavailableDatesJson.isEmpty()) {
            try {
                List<String> dateStrings = mapper.readValue(unavailableDatesJson, new TypeReference<List<String>>() {});
                for (String dateStr : dateStrings) {
                    try {
                        LocalDateTime dateTime = LocalDateTime.parse(dateStr);
                        dates.add(dateTime);
                        System.out.println("Parsed date: " + dateTime);
                    } catch (DateTimeParseException e) {
                        System.err.println("Failed to parse date: " + dateStr);
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to parse JSON dates: " + e.getMessage());
            }
        }

        ServiceDto dto = new ServiceDto();
        dto.setCategoryId(categoryId);
        dto.setNom(name);
        dto.setDescription(description);
        dto.setPrix(prix);
        dto.setPrestataireId(prestataireId);
        dto.setAfficherDans("events");

        dto.setUnavailableDateTimes(dates);

        ServiceDto savedDto = adminProductService.addProductEvents(dto, imgFile);
        return ResponseEntity.ok(savedDto);
    }

    // Mettre à jour un produit
    @PutMapping("/service/prod/{id}")
    public ResponseEntity<ServiceDto> updateProd(@PathVariable Long id,
                                                @RequestParam("categoryId") Long categoryId,
                                                @RequestParam("name") String name,

                                                @RequestParam("description") String description,
                                                @RequestParam(value = "img", required = false) MultipartFile imgFile) throws IOException {
        System.out.println("Updating product ID: " + id);
        ServiceDto dto = new ServiceDto();
        dto.setCategoryId(categoryId);
        dto.setNom(name);
        dto.setDescription(description);
        dto.setAfficherDans("prod");

        return ResponseEntity.ok(adminProductService.updateProductProd(id, dto, imgFile));
    }

    // Mettre à jour un événement
    @PutMapping("/service/events/{id}")
    public ResponseEntity<ServiceDto> updateEvents(@PathVariable Long id,
                                                  @RequestParam("categoryId") Long categoryId,
                                                  @RequestParam("name") String name,
                                                  @RequestParam("description") String description,
                                                  @RequestParam("prix") Long prix,
                                                  @RequestParam("prestataireId") Long prestataireId,

                                                  @RequestParam(value = "unavailableDates", required = false) String unavailableDatesJson,
                                                  @RequestParam(value = "img", required = false) MultipartFile imgFile) throws IOException {
        System.out.println("Updating event ID: " + id);
        ObjectMapper mapper = new ObjectMapper();
        List<LocalDateTime> dates = new ArrayList<>();
    
        if (unavailableDatesJson != null && !unavailableDatesJson.isEmpty()) {
            List<String> dateStrings = mapper.readValue(unavailableDatesJson, new TypeReference<List<String>>() {});
            for (String dateStr : dateStrings) {
                dates.add(LocalDateTime.parse(dateStr));
            }
        }
    
        ServiceDto dto = new ServiceDto();
        dto.setCategoryId(categoryId);
        dto.setNom(name);
        dto.setDescription(description);
        dto.setPrix(prix);
        dto.setPrestataireId(prestataireId);
        dto.setAfficherDans("events");

        dto.setUnavailableDateTimes(dates);
    
        return ResponseEntity.ok(adminProductService.updateProductEvents(id, dto, imgFile));
    }
    
    @GetMapping("/services/prestataire/{id}")
    public ResponseEntity<List<ServiceDto>> getByPrestataireId(@PathVariable Long id) {
        try {
            List<ServiceDto> services = adminProductService.findByPrestataireId(id)
                    .stream()
                    .map(Service::getDto)
                    .toList();
            return ResponseEntity.ok(services);
        } catch (Exception e) {
            return ResponseEntity.status(400).body(null);
        }
    }
    @PostMapping("/update-availability/{prestataireId}")
    public ResponseEntity<?> updateAvailability(
        @PathVariable Long prestataireId,
        @RequestBody List<LocalDateTime> dates) {
        adminProductService.updatePrestataireAvailability(prestataireId, dates);
        return ResponseEntity.ok("Disponibilités mises à jour avec succès");
    }
    
    // Obtenir tous les services
    @GetMapping("/services")
    public ResponseEntity<List<ServiceDto>> getAllProducts() {
        System.out.println("Fetching all services");
        List<ServiceDto> serviceDtos = adminProductService.getAllProducts();
        return ResponseEntity.ok(serviceDtos);
    }

    // Rechercher par nom
    @GetMapping("/search/{name}")
    public ResponseEntity<List<ServiceDto>> getAllProductByName(@PathVariable String name) {
        name = name.replaceAll("[\\n\\r]+", "").trim().replaceAll("[^\\x00-\\x7F]", "");
        System.out.println("Searching for services with name: " + name);
        List<ServiceDto> serviceDtos = adminProductService.getAllProductByName(name);
        return ResponseEntity.ok(serviceDtos);
    }

    // Supprimer un service
    @DeleteMapping("/delete/service/{serviceId}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long serviceId) {
        System.out.println("Deleting service ID: " + serviceId);
        boolean deleted = adminProductService.deleteProduct(serviceId);
        if (deleted) {
            return ResponseEntity.ok("Produit supprimé avec succès.");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produit non trouvé.");
    }
    @PutMapping("/update/service/status/{serviceId}")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long serviceId,
            @RequestParam String status) {
        try {
            ServiceStatus parsedStatus = ServiceStatus.valueOf(status.toUpperCase());
            boolean updated = adminProductService.updateStatus(serviceId, parsedStatus);
            return updated
                ? ResponseEntity.ok("Statut mis à jour avec succès.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produit non trouvé.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Statut invalide.");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
    
    
    // Obtenir un service par ID
    @GetMapping("/service/{serviceId}")
    public ResponseEntity<ServiceDto> getProductById(@PathVariable Long serviceId) {
        System.out.println("Fetching service ID: " + serviceId);
        ServiceDto productDto = adminProductService.getProductById(serviceId);
        if (productDto != null) {
            return ResponseEntity.ok(productDto);
        }
        return ResponseEntity.notFound().build();
    }

    // Obtenir les services par type d'affichage
    @GetMapping("/services/affichage/{type}")
    public ResponseEntity<List<ServiceDto>> getByAffichage(@PathVariable String type) {
        System.out.println("Fetching services for afficherDans: " + type);
        return ResponseEntity.ok(adminProductService.getServicesByAffichage(type));
    }

    // Rechercher des réservations
    @GetMapping("/reservations/search")
    public ResponseEntity<List<ReservationDto>> searchReservations(@RequestParam String name) {
        System.out.println("Searching reservations for user: " + name);
        List<ReservationDto> result = reservationEventsService.searchReservationsByUserName(name);
        return ResponseEntity.ok(result);
    }

    // Rechercher des commandes
    @GetMapping("/orders/search")
    public ResponseEntity<List<ReservationDto>> searchOrders(@RequestParam String name) {
        System.out.println("Searching orders for user: " + name);
        List<ReservationDto> result = reservationEventsService.searchReservationsProdByUserName(name);
        return ResponseEntity.ok(result);
    }
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ServiceDto>> getServicesByCategory(@PathVariable Long categoryId) {
        List<ServiceDto> services = adminProductService.getServicesByCategory(categoryId);
        return ResponseEntity.ok(services);
    }
    

}