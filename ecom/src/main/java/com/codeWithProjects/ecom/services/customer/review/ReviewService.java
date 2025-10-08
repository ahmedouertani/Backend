package com.codeWithProjects.ecom.services.customer.review;

import java.io.IOException;
import java.util.List;

import com.codeWithProjects.ecom.dto.ReviewDto;
import com.codeWithProjects.ecom.dto.SeevicesReserverResponseDto;

public interface ReviewService {
    SeevicesReserverResponseDto getOrderedProductsDetailsByOrderId(Long reservationId);
    ReviewDto giveReview(ReviewDto reviewDto) throws IOException;
    SeevicesReserverResponseDto getOrderedEventsDetailsByReservationId(Long reservationId);
    List<ReviewDto> getReviewsByEventId(Long eventId);
    void deleteReviewById(Long reviewId);
    SeevicesReserverResponseDto getOrderedProdDetailsByReservationId(Long reservationId);
    List<ReviewDto> getReviewsByProdId(Long prodId) ;

}
