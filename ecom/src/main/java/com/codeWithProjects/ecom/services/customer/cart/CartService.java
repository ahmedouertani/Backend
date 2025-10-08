package com.codeWithProjects.ecom.services.customer.cart;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;

import com.codeWithProjects.ecom.dto.AjouterDemandes;
import com.codeWithProjects.ecom.dto.DemandeDto;
import com.codeWithProjects.ecom.dto.PlaceOrderDto;
import com.codeWithProjects.ecom.dto.ReservationDto;

public interface CartService {
     ResponseEntity<?> addProductToCart(AjouterDemandes ajouterDemandes);

     List<DemandeDto> getCartByUserId(Long userId);
     // ReservationDto applyCopon(Long userId, String code);
     // DemandeDto increaseProductQuantity(AjouterDemandes dto);
     // DemandeDto decreaseProductQuantity(AjouterDemandes dto);
     // ReservationDto placeOrder(PlaceOrderDto placeOrderDto);
     List<ReservationDto> getMyPlacedOrders(Long userId);
     void clearCartByUserId(Long userId);
     // void deleteCartItemByServiceIdAndUserId(Long serviceId, Long userId);
     ReservationDto searchOrderByTrackingId(UUID trackingId);
     ResponseEntity<?> deleteOrderForCustomer(Long reservationId, Long userId);
     List<ReservationDto> placeOrder(PlaceOrderDto dto);
     void deleteDemande(Long demandeId);
     int countItemsInCart(Long userId);}
