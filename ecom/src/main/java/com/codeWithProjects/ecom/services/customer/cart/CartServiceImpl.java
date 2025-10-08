package com.codeWithProjects.ecom.services.customer.cart;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.codeWithProjects.ecom.dto.AjouterDemandes;
import com.codeWithProjects.ecom.dto.DemandeDto;
import com.codeWithProjects.ecom.dto.PlaceOrderDto;
import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.entity.Demande;
import com.codeWithProjects.ecom.entity.Reservation;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.exeptions.ValidationExeption;
import com.codeWithProjects.ecom.repository.*;

@Service
public class CartServiceImpl implements CartService {

    private final ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DemandeRepository demandeRepository;

    @Autowired
    private ServiceRespository serviceRespository;

    public CartServiceImpl(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public ResponseEntity<?> addProductToCart(AjouterDemandes ajouterDemandes) {
        Optional<com.codeWithProjects.ecom.entity.Service> optionalService = serviceRespository.findById(ajouterDemandes.getServiceId());
        Optional<User> user = userRepository.findById(ajouterDemandes.getUserId());
    
        if (optionalService.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Produit non trouvé."));
        }
    
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Utilisateur non trouvé."));
        }
    
        // ✅ Vérifie si déjà dans la table demande
        boolean existeDeja = demandeRepository.existsByUserIdAndServiceId(
            ajouterDemandes.getUserId(),
            ajouterDemandes.getServiceId()
        );
    
        if (existeDeja) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Produit déjà dans le panier."));
        }
    
        // ✅ Sinon l'ajouter
        Demande demande = new Demande();
        demande.setService(optionalService.get());
        demande.setUser(user.get());
        demande.setImage(optionalService.get().getImg() != null
                ? Base64.getEncoder().encodeToString(optionalService.get().getImg())
                : "");
    
        demandeRepository.save(demande);
    
        return ResponseEntity.ok(Map.of("message", "Produit ajouté au panier."));
    }
    

    @Override
    public List<DemandeDto> getCartByUserId(Long userId) {
        List<Demande> demandeList = demandeRepository.findByUserId(userId);

        if (demandeList.isEmpty()) {
            throw new RuntimeException("Aucun produit trouvé dans le panier pour l'utilisateur " + userId);
        }

        return demandeList.stream()
                .map(Demande::getDemandeDto)
                .collect(Collectors.toList());
    }

    public List<ReservationDto> placeOrder(PlaceOrderDto dto) {
    Optional<User> userOpt = userRepository.findById(dto.getUserId());
    if (userOpt.isEmpty()) {
        throw new ValidationExeption("Utilisateur introuvable.");
    }

    List<Demande> cartItems = demandeRepository.findByUserId(dto.getUserId());
    if (cartItems.isEmpty()) {
        throw new ValidationExeption("Espace Demande vide.");
    }

    List<ReservationDto> allReservations = new ArrayList<>();

    for (Demande demande : cartItems) {
        com.codeWithProjects.ecom.entity.Service 
        fullService =serviceRespository.findById(demande.getService().getId()).orElseThrow();

        Reservation reservation = new Reservation();
        reservation.setUser(userOpt.get());
        reservation.setOrderStatus(OrderStatus.ENATTENTE);
reservation.setDate(LocalDateTime.now());
        reservation.setTrackingId(UUID.randomUUID());
        reservation.setReservationDescription(dto.getReservationDescription());
        reservation.setAdresse(dto.getAdresse());
        reservation.setService(fullService);
        reservation.setTelephone(userOpt.get().getTelephone());


        Reservation saved = reservationRepository.save(reservation);

        ReservationDto reservationDto = saved.getResevationDto();
        allReservations.add(reservationDto);
    }

    // Vider le panier de demandes une fois toutes les réservations faites
    demandeRepository.deleteAll(cartItems);

    return allReservations;
}

    public List<ReservationDto> getMyPlacedOrders(Long userId) {
        return reservationRepository.findByUserIdAndOrderStatusIn(userId,
                List.of(OrderStatus.ENATTENTE, OrderStatus.ANNULLEE, OrderStatus.ACCEPTER))
                .stream()
                .map(Reservation::getResevationDto)
                .collect(Collectors.toList());
    }

    public ReservationDto searchOrderByTrackingId(UUID trackingId) {
        Optional<Reservation> optionalOrder = reservationRepository.findByTrackingId(trackingId);

        return optionalOrder.map(Reservation::getResevationDto).orElse(null);
    }

    public void deleteOrder(Long reservationId) {
        Optional<Reservation> optionalOrder = reservationRepository.findById(reservationId);
        if (optionalOrder.isPresent()) {
            reservationRepository.delete(optionalOrder.get());
        } else {
            throw new RuntimeException("Commande non trouvée avec ID : " + reservationId);
        }
    }

    // @Override
    // public void deleteCartItemByServiceIdAndUserId(Long serviceId, Long userId) {
    //     Optional<Demande> optionalCartItem = demandeRepository.findByServiceIdAndUserId(serviceId, userId);
    //     if (optionalCartItem.isPresent()) {
    //         demandeRepository.delete(optionalCartItem.get());
    //     } else {
    //         throw new ValidationExeption("Produit non trouvé dans le panier de cet utilisateur.");
    //     }
    // }
    @Override
    public void deleteDemande(Long demandeId) {
        if (!demandeRepository.existsById(demandeId)) {
            throw new ValidationExeption("Demande non trouvée avec l'ID : " + demandeId);
        }
        try {
            demandeRepository.deleteById(demandeId);
        } catch (Exception e) {
            throw new ValidationExeption("Échec de la suppression : " + e.getMessage());
        }
    }
    @Override
    public void clearCartByUserId(Long userId) {
        List<Demande> cartItems = demandeRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new ValidationExeption("Aucun produit dans le panier.");
        }
        demandeRepository.deleteAll(cartItems);
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteOrderForCustomer(Long reservationId, Long userId) {
        Optional<Reservation> optionalOrder = reservationRepository.findByIdAndUserId(reservationId, userId);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Commande non trouvée ou ne vous appartient pas."));
        }

        Reservation reservation = optionalOrder.get();

        if (reservation.getOrderStatus() == OrderStatus.ACCEPTER) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Les commandes livrées ne peuvent pas être supprimées."));
        }

        reservationRepository.delete(reservation);

        return ResponseEntity.ok(Map.of("message", "Commande supprimée avec succès."));
    }

        @Override
    public int countItemsInCart(Long userId) {
        return demandeRepository.countByUserId(userId);
    }
}