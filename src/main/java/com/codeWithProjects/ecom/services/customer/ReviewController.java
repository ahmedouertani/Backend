
package com.codeWithProjects.ecom.services.customer;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.ReviewDto;
import com.codeWithProjects.ecom.dto.SeevicesReserverResponseDto;
import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.entity.Review;
import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.repository.ReservationEventsRepository;
import com.codeWithProjects.ecom.repository.ReviewRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;
import com.codeWithProjects.ecom.services.customer.review.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class ReviewController {

    private final ReviewService reviewService;
    private final ServiceRespository serviceRespository;
    private final ReviewRepository reviewRepository;
    private final ReservationEventsRepository reservationEventsRepository;


    @GetMapping("/ordered-products/{reservationId}")
    public ResponseEntity<SeevicesReserverResponseDto> getOrderedProductsDetailsByOrderId(@PathVariable Long reservationId){
        return ResponseEntity.ok(reviewService.getOrderedProductsDetailsByOrderId(reservationId));
    }

    @PostMapping("/review")
    public ResponseEntity<?> giveReview(@ModelAttribute ReviewDto reviewDto) {
        try {
            ReviewDto savedReview = reviewService.giveReview(reviewDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedReview);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur serveur lors de l'enregistrement de l'image.");
        }
    }
    
    @GetMapping("/ordered-events/{reservationId}")
public ResponseEntity<SeevicesReserverResponseDto> getEventsDetailsByReservation(@PathVariable Long reservationId){
    return ResponseEntity.ok(reviewService.getOrderedEventsDetailsByReservationId(reservationId));
}

@GetMapping("/ordered-prod/{reservationId}")
public ResponseEntity<SeevicesReserverResponseDto> getProdDetailsByReservation(@PathVariable Long reservationId){
    return ResponseEntity.ok(reviewService.getOrderedProdDetailsByReservationId(reservationId));
}
@GetMapping("/services/{id}")
public ResponseEntity<Map<String, Object>> getProductDetail(@PathVariable Long id) {
    Optional<Service> optional = serviceRespository.findById(id);
    if (optional.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    ServiceDto dto = optional.get().getDto(); // Assure-toi que cette méthode existe et renvoie bien les infos du produit

    List<ReviewDto> reviewDtos = reviewRepository.findAllByServiceId(id).stream()
        .map(Review::getDto)
        .collect(Collectors.toList());

    Map<String, Object> response = new HashMap<>();
    response.put("productDto", dto);
    response.put("reviewDtoList", reviewDtos);

    return ResponseEntity.ok(response);
}
@GetMapping("/events/{eventId}")
public ResponseEntity<Map<String, Object>> getEventDetail(@PathVariable Long eventId) {
    Optional<Service> optional = serviceRespository.findById(eventId);  // 👈 chercher dans les services
    if (optional.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    ServiceDto dto = optional.get().getDto();

    Map<String, Object> response = new HashMap<>();
    response.put("eventDto", dto); // 👈 garder le nom eventDto car utilisé dans Angular
    return ResponseEntity.ok(response);
}

@GetMapping("/prod/{prodId}")
public ResponseEntity<Map<String, Object>> getProdDetail(@PathVariable Long prodId) {
    Optional<Service> optional = serviceRespository.findById(prodId);  // 👈 chercher dans les services
    if (optional.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    ServiceDto dto = optional.get().getDto();

    Map<String, Object> response = new HashMap<>();
    response.put("prodDto", dto); // 👈 garder le nom eventDto car utilisé dans Angular
    return ResponseEntity.ok(response);
}
@GetMapping("/reviews/events/{eventId}")
public ResponseEntity<List<ReviewDto>> getReviewsByEventId(@PathVariable Long eventId) {
    List<ReviewDto> reviews = reviewService.getReviewsByEventId(eventId);
    return ResponseEntity.ok(reviews);
}
@GetMapping("/reviews/prod/{prodId}")
public ResponseEntity<List<ReviewDto>> getReviewsByProdId(@PathVariable Long prodId) {
    List<ReviewDto> reviews = reviewService.getReviewsByProdId(prodId);
    return ResponseEntity.ok(reviews);
}
}