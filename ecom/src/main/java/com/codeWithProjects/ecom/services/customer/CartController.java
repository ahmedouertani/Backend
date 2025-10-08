package com.codeWithProjects.ecom.services.customer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.AjouterDemandes;
import com.codeWithProjects.ecom.dto.DemandeDto;
import com.codeWithProjects.ecom.dto.PlaceOrderDto;
import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.exeptions.ValidationExeption;
import com.codeWithProjects.ecom.repository.DemandeRepository;
import com.codeWithProjects.ecom.services.customer.cart.CartService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    DemandeRepository demandeRepository;

    @PostMapping("/demande")
    public ResponseEntity<?> addProductToCart(@RequestBody AjouterDemandes ajouterDemandes) {
        return cartService.addProductToCart(ajouterDemandes);
    }

    @GetMapping("/demande/{userId}")
    public ResponseEntity<?> getCartByUserId(@PathVariable Long userId) {
        List<DemandeDto> reservationDto = cartService.getCartByUserId(userId);
        return reservationDto != null 
            ? ResponseEntity.ok(reservationDto)
            : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Espace Demande  vide.");
    }
    // @GetMapping("/copon/{userId}/{code}")
    // public ResponseEntity<?> applyCopon(@PathVariable Long userId, @PathVariable String code){
    //     code = code.trim(); // ✅ Supprime les espaces et retours à la ligne
    
    //     try {
    //         ReservationDto orderDto = cartService.applyCopon(userId, code);
    //         return ResponseEntity.ok(orderDto);
    //     } catch (ValidationExeption ex) {
    //         return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    //     }
    // }

//     @PostMapping("/addition")
//     public ResponseEntity<CartItemsDto> increaseProductQuantity(@RequestBody AddProductInCartDto dto) {
// return ResponseEntity.status(HttpStatus.CREATED).body(cartService.increaseProductQuantity(dto)) ;
//     }

//     @PostMapping("/soustraction")
//     public ResponseEntity<CartItemsDto> decreaseProductQuantity(@RequestBody AddProductInCartDto dto) {
//         return ResponseEntity.status(HttpStatus.CREATED).body(cartService.decreaseProductQuantity(dto));
//     }
    
@PostMapping("/placeOrder")
public ResponseEntity<List<ReservationDto>> placeOrder(@RequestBody PlaceOrderDto placeOrderDto) {
    List<ReservationDto> reservations = cartService.placeOrder(placeOrderDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(reservations);
}

    @GetMapping("/myOrders/{userId}")
    public ResponseEntity<List<ReservationDto>> getMyPlacedOrders(@PathVariable Long userId){
        return ResponseEntity.ok(cartService.getMyPlacedOrders(userId));
    }

   
    
    @DeleteMapping("/demande/delete/{demandeId}")
    public ResponseEntity<?> deleteDemande(@PathVariable Long demandeId) {
        try {
            cartService.deleteDemande(demandeId);
            return ResponseEntity.ok(Map.of("message", "Demande supprimée"));
        } catch (ValidationExeption e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erreur interne : " + e.getMessage()));
        }
    }
    @DeleteMapping("/demande/clear/{userId}")
    public ResponseEntity<Map<String, String>> clearCart(@PathVariable Long userId) {
        cartService.clearCartByUserId(userId);
        
        // Retourne une réponse JSON explicite
        Map<String, String> response = new HashMap<>();
        response.put("message", "Demande vidé avec succès.");
        return ResponseEntity.ok(response);
    }
    // 🔥 Gérer proprement les exceptions
@ExceptionHandler(ValidationExeption.class)
public ResponseEntity<?> handleValidationException(ValidationExeption ex) {
    Map<String, String> errorResponse = new HashMap<>();
    errorResponse.put("message", ex.getMessage());
    return ResponseEntity.badRequest().body(errorResponse);
}

@DeleteMapping("/reservation/{reservationId}/{userId}")
public ResponseEntity<?> deleteOrderForCustomer(
        @PathVariable Long reservationId,
        @PathVariable Long userId) {
    return cartService.deleteOrderForCustomer(reservationId, userId);
}
@GetMapping("/demande/count/{userId}")
public ResponseEntity<Integer> getCartCount(@PathVariable Long userId) {
    int count = cartService.countItemsInCart(userId);
    return ResponseEntity.ok(count);
}
}
