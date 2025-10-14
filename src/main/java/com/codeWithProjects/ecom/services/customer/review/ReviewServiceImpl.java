package com.codeWithProjects.ecom.services.customer.review;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.ReviewDto;
import com.codeWithProjects.ecom.dto.SeevicesReserverResponseDto;
import com.codeWithProjects.ecom.dto.ServiceDto;
import com.codeWithProjects.ecom.entity.Reservation;
import com.codeWithProjects.ecom.entity.Review;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.repository.ReservationEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationRepository;
import com.codeWithProjects.ecom.repository.ReviewRepository;
import com.codeWithProjects.ecom.repository.ServiceRespository;
import com.codeWithProjects.ecom.repository.UserRepository;
import com.codeWithProjects.ecom.entity.ReservationEvents;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReservationRepository reservationRepository;
    private final ServiceRespository serviceRespository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
private final ReservationEventsRepository reservationEventsRepository;

@Override
    public SeevicesReserverResponseDto getOrderedProductsDetailsByOrderId(Long reservationId) {
        Optional<Reservation> optionalOrder = reservationRepository.findById(reservationId);
        SeevicesReserverResponseDto responseDto = new SeevicesReserverResponseDto();

        if (optionalOrder.isPresent()) {
            Reservation reservation = optionalOrder.get();
            com.codeWithProjects.ecom.entity.Service service = reservation.getService();

            if (service != null) {
                ServiceDto dto = new ServiceDto();
                dto.setId(service.getId());
                dto.setNom(service.getNom());
                dto.setByteImg(service.getImg());

                List<ServiceDto> serviceDtosList = new ArrayList<>();
                serviceDtosList.add(dto);
                responseDto.setServiceDtosList(serviceDtosList);

                System.out.println("✅ Service trouvé : " + service.getNom());
            } else {
                System.out.println("❌ Aucun service lié à cette réservation !");
            }
        } else {
            System.out.println("❌ Réservation introuvable avec ID : " + reservationId);
        }

        return responseDto;
    }
    @Override
public ReviewDto giveReview(ReviewDto reviewDto) throws IOException {
    System.out.println("✅ ReviewDto reçu : " + reviewDto);

    if (reviewDto.getUserId() == null) {
        throw new IllegalArgumentException("L'utilisateur est obligatoire pour laisser un avis");
    }

    Optional<User> optionalUser = userRepository.findById(reviewDto.getUserId());
    if (optionalUser.isEmpty()) {
        throw new IllegalArgumentException("Utilisateur non trouvé pour l'ID : " + reviewDto.getUserId());
    }

    Review review = new Review();
    review.setRating(reviewDto.getRating());
    review.setDescription(reviewDto.getDescription());
    review.setUser(optionalUser.get());

    if (reviewDto.getServiceId() != null && reviewDto.getServiceId() > 0) {
        Optional<com.codeWithProjects.ecom.entity.Service> optionalService = serviceRespository.findById(reviewDto.getServiceId());
        optionalService.ifPresentOrElse(review::setService, () -> {
            throw new IllegalArgumentException("Service non trouvé pour l'ID : " + reviewDto.getServiceId());
        });
    }

    if (reviewDto.getReservationEventId() != null && reviewDto.getReservationEventId() > 0) {
        Optional<ReservationEvents> optionalEvent = reservationEventsRepository.findById(reviewDto.getReservationEventId());
        optionalEvent.ifPresentOrElse(review::setReservationEvent, () -> {
            throw new IllegalArgumentException("Événement non trouvé pour l'ID : " + reviewDto.getReservationEventId());
        });
    }
    if (reviewDto.getReservationProdId() != null && reviewDto.getReservationProdId() > 0) {
        Optional<Reservation> optional = reservationRepository.findById(reviewDto.getReservationProdId());
        optional.ifPresentOrElse(review::setReservationProd, () -> {
            throw new IllegalArgumentException("Événement non trouvé pour l'ID : " + reviewDto.getReservationProdId());
        });
    }
    if (review.getService() == null && review.getReservationEvent() == null && review.getReservationProd() == null) {
        throw new IllegalArgumentException("Un avis doit être lié à un service ou à un événement.");
    }

    if (reviewDto.getImg() != null && !reviewDto.getImg().isEmpty()) {
        review.setImg(reviewDto.getImg().getBytes());
    }

    Review savedReview = reviewRepository.save(review);
    return savedReview.getDto();
}

    
    @Override
    public SeevicesReserverResponseDto getOrderedEventsDetailsByReservationId(Long reservationId) {
        Optional<ReservationEvents> reservationOpt = reservationEventsRepository.findById(reservationId);
        SeevicesReserverResponseDto dto = new SeevicesReserverResponseDto();

        if (reservationOpt.isPresent()) {
            ReservationEvents r = reservationOpt.get();
            ServiceDto serviceDto = new ServiceDto();
            serviceDto.setId(r.getService().getId());
            serviceDto.setNom(r.getService().getNom());
            serviceDto.setByteImg(r.getService().getImg());

            dto.setServiceDtosList(List.of(serviceDto));
        }
        return dto;
    }
    @Override
    public SeevicesReserverResponseDto getOrderedProdDetailsByReservationId(Long reservationId) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(reservationId);
        SeevicesReserverResponseDto dto = new SeevicesReserverResponseDto();

        if (reservationOpt.isPresent()) {
            Reservation r = reservationOpt.get();
            ServiceDto serviceDto = new ServiceDto();
            serviceDto.setId(r.getService().getId());
            serviceDto.setNom(r.getService().getNom());
            serviceDto.setByteImg(r.getService().getImg());

            dto.setServiceDtosList(List.of(serviceDto));
        }
        return dto;
    }
    @Override
    public List<ReviewDto> getReviewsByEventId(Long eventId) {
        return reviewRepository.findAllByReservationEvent_Service_Id(eventId)
            .stream()
            .map(Review::getDto)
            .collect(Collectors.toList());
    }
    @Override
    public List<ReviewDto> getReviewsByProdId(Long prodId) {
        return reviewRepository.findAllByReservationProd_Service_Id(prodId)
            .stream()
            .map(Review::getDto)
            .collect(Collectors.toList());
    }
    @Override
    public void deleteReviewById(Long reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new IllegalArgumentException("L'avis avec ID " + reviewId + " n'existe pas");
        }
        reviewRepository.deleteById(reviewId);
    }
    
}
