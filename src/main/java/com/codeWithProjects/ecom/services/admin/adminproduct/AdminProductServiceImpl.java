package com.codeWithProjects.ecom.services.admin.adminproduct;

import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.repository.CategoryRepository;
import com.codeWithProjects.ecom.repository.ReservationEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;
import com.codeWithProjects.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class AdminProductServiceImpl implements AdminProductService {

    private final UserRepository userRepository;
    private final ServiceRespository serviceRespository;
    private final CategoryRepository categoryRepository;
    private final ReservationEventsRepository reservationEventsRepository;
private final ReservationRepository reservationRepository;

    @Override
    public List<ServiceDto> getAllProductByName(String name) {
        System.out.println("Searching services by name: " + name);
        List<Service> products = serviceRespository.findAllByNomContaining(name);
        System.out.println("Found " + products.size() + " services");
        return products.stream()
                .map(Service::getDto)
                .collect(Collectors.toList());
    }
   
    public List<ServiceDto> searchServices(String name, Long minPrice, Long maxPrice, List<LocalDateTime> unavailableDates) {
        System.out.println("Recherche de services avec filtres:");
        
        // Récupérer tous les services
        List<Service> allServices = serviceRespository.findAll();
        System.out.println("Nombre de services récupérés: " + allServices.size());
    
        List<Service> filteredServices = allServices.stream()
            // Filtre par nom
            .filter(service -> {
                if (name == null || name.isBlank()) return true;
                boolean matches = service.getNom() != null && service.getNom().toLowerCase().contains(name.toLowerCase());
                System.out.println("Service: " + service.getNom() + ", Matches Nom: " + matches);
                return matches;
            })
            
            // Filtre par prix
            .filter(service -> {
                Long prix = service.getPrix();
                if (prix == null) return true; // Accepter les services avec un prix null
                if (minPrice != null && prix < minPrice) return false;
                if (maxPrice != null && prix > maxPrice) return false;
                System.out.println("Service: " + service.getNom() + ", Prix: " + prix + " correspond aux filtres de prix");
                return true;
            })
            
            // Filtre par dates indisponibles
            .filter(service -> {
                if (unavailableDates == null || unavailableDates.isEmpty()) return true;
                List<LocalDateTime> serviceUnavailableDates = service.getUnavailableDateTimes();
                if (serviceUnavailableDates == null || serviceUnavailableDates.isEmpty()) return true; // Accepter les services sans dates d'indisponibilité
                boolean matches = unavailableDates.stream().noneMatch(serviceUnavailableDates::contains);
                System.out.println("Service: " + service.getNom() + ", Matches dates indisponibles: " + matches);
                return matches;
            })
            
            .collect(Collectors.toList());
    
        System.out.println("Nombre de services après filtrage: " + filteredServices.size());
    
        return filteredServices.stream()
                .map(Service::getDto)
                .collect(Collectors.toList());
    }
    





@Override
    public boolean deleteProduct(Long id) {
        System.out.println("Deleting service ID: " + id);
        Optional<Service> optionalProduct = serviceRespository.findById(id);
        if (optionalProduct.isPresent()) {
            serviceRespository.deleteById(id);
            System.out.println("Service deleted successfully");
            return true;
        }
        System.out.println("Service not found");
        return false;
    }
    @Override
    public List<ServiceDto> searchServices(String name, Long minPrice, Long maxPrice, LocalDateTime date) {
        return serviceRespository.findAll().stream()
            .filter(service -> name == null || service.getNom().toLowerCase().contains(name.toLowerCase()))
            .filter(service -> minPrice == null || service.getPrix() >= minPrice)
            .filter(service -> maxPrice == null || service.getPrix() <= maxPrice)
            .filter(service -> date == null || !service.getUnavailableDateTimes().contains(date))
            .map(Service::getDto)
            .collect(Collectors.toList());
    }
    
    public List<ServiceDto> findAvailableServices(String filterType, String name, LocalDateTime date, Long minPrice, Long maxPrice) {
        List<Service> services = serviceRespository.findAll();

        return services.stream()
                .filter(service -> {
                    switch (filterType) {
                        case "name":
                            return name != null && service.getNom().toLowerCase().contains(name.toLowerCase());
                        case "date":
                            return date != null && isAvailable(service, date);
                        case "price":
                            return (minPrice == null || service.getPrix() >= minPrice) &&
                                   (maxPrice == null || service.getPrix() <= maxPrice);
                        default:
                            return true;
                    }
                })
                .map(Service::getDto)
                .collect(Collectors.toList());
    }

    private boolean isAvailable(Service service, LocalDateTime date) {
        return service.getUnavailableDateTimes().stream()
                .noneMatch(unavailableDate -> unavailableDate.toLocalDate().isEqual(date.toLocalDate()));
    }
    @Override
    public ServiceDto getProductById(Long productId) {
        System.out.println("Fetching service ID: " + productId);
        Optional<Service> optionalService = serviceRespository.findById(productId);
        if (optionalService.isPresent()) {
            return optionalService.get().getDto();
        }
        System.out.println("Service not found");
        return null;
    }

    @Override
    public ServiceDto addProductProd(ServiceDto dto, MultipartFile imgFile) throws IOException {
        System.out.println("Adding product: " + dto.getNom());
        Service service = new Service();
        service.setNom(dto.getNom());
        service.setDescription(dto.getDescription());
        service.setAfficherDans("prod");

        service.setCategory(categoryRepository.findById(dto.getCategoryId()).orElseThrow());
        if (imgFile != null && !imgFile.isEmpty()) {
            service.setImg(imgFile.getBytes());
        }
        Service savedService = serviceRespository.save(service);
        System.out.println("Product saved: " + savedService.getNom());
        return savedService.getDto();
    }

    @Override
    public ServiceDto addProductEvents(ServiceDto dto, MultipartFile imgFile) throws IOException {
        System.out.println("Adding event: " + dto.getNom());
        Service service = new Service();
        service.setNom(dto.getNom());
        service.setDescription(dto.getDescription());
        service.setPrix(dto.getPrix());
        service.setAfficherDans("events");

        service.setCategory(categoryRepository.findById(dto.getCategoryId()).orElseThrow());
        service.setPrestataire(userRepository.findById(dto.getPrestataireId()).orElseThrow());
        service.setUnavailableDateTimes(dto.getUnavailableDateTimes());
        if (imgFile != null && !imgFile.isEmpty()) {
            service.setImg(imgFile.getBytes());
        }
        Service savedService = serviceRespository.save(service);
        System.out.println("Event saved: " + savedService.getNom());
        return savedService.getDto();
    }

    @Override
    public ServiceDto updateProductProd(Long id, ServiceDto dto, MultipartFile imgFile) throws IOException {
        System.out.println("Updating product ID: " + id);
        Service service = serviceRespository.findById(id).orElseThrow();
        service.setNom(dto.getNom());
        service.setDescription(dto.getDescription());
        service.setAfficherDans("prod");
        service.setCategory(categoryRepository.findById(dto.getCategoryId()).orElseThrow());
        if (imgFile != null && !imgFile.isEmpty()) {
            service.setImg(imgFile.getBytes());
        }

        Service savedService = serviceRespository.save(service);
        System.out.println("Product updated: " + savedService.getNom());
        return savedService.getDto();
    }

    @Override
    public ServiceDto updateProductEvents(Long id, ServiceDto dto, MultipartFile imgFile) throws IOException {
        System.out.println("Updating event ID: " + id);
        Service service = serviceRespository.findById(id).orElseThrow();
        service.setNom(dto.getNom());
        service.setDescription(dto.getDescription());
        service.setPrix(dto.getPrix());
        service.setAfficherDans("events");
        service.setCategory(categoryRepository.findById(dto.getCategoryId()).orElseThrow());
        service.setPrestataire(userRepository.findById(dto.getPrestataireId()).orElseThrow());
        service.setUnavailableDateTimes(dto.getUnavailableDateTimes());

        if (imgFile != null && !imgFile.isEmpty()) {
            service.setImg(imgFile.getBytes());
        }
    
        Service savedService = serviceRespository.save(service);
        System.out.println("Event updated: " + savedService.getNom());
        return savedService.getDto();
    }
    

    @Override
    public List<ServiceDto> getAllProducts() {
        System.out.println("Fetching all services");
        List<Service> services = serviceRespository.findAll();
        System.out.println("Found " + services.size() + " services");
        return services.stream()
                .map(Service::getDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceDto> getServicesByAffichage(String afficherDans) {
        System.out.println("Fetching services for afficherDans: " + afficherDans);
        List<Service> services = serviceRespository.findByAfficherDans(afficherDans);
        System.out.println("Found " + services.size() + " services for " + afficherDans);
        return services.stream()
                .map(Service::getDto)
                .collect(Collectors.toList());
    }

    public void updatePrestataireAvailability(Long prestataireId, List<LocalDateTime> dates) {
        try {
            List<Service> services = serviceRespository.findByPrestataireId(prestataireId);
            if (services.isEmpty()) {
                throw new RuntimeException("Aucun service trouvé pour le prestataire ID: " + prestataireId);
            }
    
            for (Service service : services) {
                List<LocalDateTime> oldDates = service.getUnavailableDateTimes();
    
                if (oldDates != null && !oldDates.isEmpty()) {
                    List<LocalDateTime> datesSupprimees = oldDates.stream()
                        .filter(date -> !dates.contains(date))
                        .collect(Collectors.toList());
    
                    for (LocalDateTime dateSupprimee : datesSupprimees) {
                        List<ReservationEvents> reservations = reservationEventsRepository
                            .findByServiceIdAndDate(service.getId(), dateSupprimee);
    
                        for (ReservationEvents res : reservations) {
                            res.setOrderStatus(OrderStatus.ANNULLEE);
                            reservationEventsRepository.save(res);
                            System.out.println("❌ Réservation ID " + res.getId() + " annulée car la date a été retirée.");
                        }
                    }
                }
    
                service.setUnavailableDateTimes(new ArrayList<>(dates));
                serviceRespository.save(service);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la mise à jour des disponibilités : " + e.getMessage(), e);
        }
    }

public List<Service> findByPrestataireId(Long prestataireId) {
    return serviceRespository.findByPrestataireId(prestataireId);
}

@Override
public List<ServiceDto> getServicesByCategory(Long categoryId) {
    List<Service> services = serviceRespository.findByCategoryId(categoryId);
    return services.stream().map(Service::getDto).collect(Collectors.toList());
}
@Override
public boolean updateStatus(Long id, ServiceStatus status) {
    Optional<Service> optionalProduct = serviceRespository.findById(id);

    if (optionalProduct.isPresent()) {
        Service service = optionalProduct.get();

        // 🔵 Plus aucune vérification sur les réservations.
        service.setStatus(status);
        serviceRespository.save(service);
        return true;
    }

    return false;
}



}