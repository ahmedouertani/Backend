package com.codeWithProjects.ecom.entity;

import java.util.Base64;

import com.codeWithProjects.ecom.dto.ReviewDto;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating;
    private String description;

    @ManyToOne
    private User user;

    @ManyToOne
    private Service service;

    @ManyToOne
    @JoinColumn(name = "reservation_event_id")
    private ReservationEvents reservationEvent;

    @ManyToOne
    @JoinColumn(name = "reservation_Prod_id")
    private Reservation reservationProd;

    @Lob
    private byte[] img;

    public ReviewDto getDto() {
        ReviewDto dto = new ReviewDto();
        dto.setId(this.id);
        dto.setRating(this.rating);
        dto.setDescription(this.description);
        dto.setUserName(this.user != null ? this.user.getNom() : null);
        dto.setUserId(this.user != null ? this.user.getId() : null);
        dto.setReturnedImg(this.img != null ? Base64.getEncoder().encodeToString(this.img) : null);

        if (this.service != null) {
            dto.setServiceId(this.service.getId());
        }

        if (this.reservationEvent != null) {
            dto.setReservationEventId(this.reservationEvent.getId());
        }
        if (this.reservationProd != null) {
            dto.setReservationEventId(this.reservationProd.getId());
        }
        return dto;
    }
}