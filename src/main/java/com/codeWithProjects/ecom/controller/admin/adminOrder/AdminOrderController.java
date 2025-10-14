package com.codeWithProjects.ecom.controller.admin.adminOrder;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codeWithProjects.ecom.dto.AnalyticsResponse;
import com.codeWithProjects.ecom.dto.ReservationDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    @GetMapping("/placedOrders")
    public ResponseEntity<List<ReservationDto>> getAllPlacedOrders() {
        return ResponseEntity.ok(adminOrderService.getAllPlacedOrders());
    }


    @PutMapping("/reservation/{reservationId}/{status}")
    public ResponseEntity<?> changeOrderStatus(@PathVariable Long reservationId, @PathVariable String status) {
        ReservationDto orderDto = adminOrderService.changeOrderStatus(reservationId, status);
        if (orderDto == null)
            return new ResponseEntity<>("Something went wrong!", HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.OK).body(orderDto);
    }
    @GetMapping("/reservation/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(adminOrderService.calculateAnalytics());
    }
    @GetMapping("/reservation-events/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalyticsEvents() {
        return ResponseEntity.ok(adminOrderService.calculateAnalyticsForEvents());
    }
    

    
    // @DeleteMapping("/delete-reservation/{reservationId}")
    // public ResponseEntity<Map<String, String>> deleteOrder(@PathVariable Long reservationId) {
    //     try {
    //         boolean isDeleted = adminOrderService.deleteOrder(reservationId);
    //         if (isDeleted) {
    //             return ResponseEntity.ok(Collections.singletonMap("message", "Order deleted successfully"));
    //         }
    //         return ResponseEntity.status(HttpStatus.NOT_FOUND)
    //                 .body(Collections.singletonMap("error", "Order not found"));
    //     } catch (Exception e) {
    //         return ResponseEntity.internalServerError()
    //                 .body(Collections.singletonMap("error", "Delete failed: " + e.getMessage()));
    //     }
    // }

}


