package com.codeWithProjects.ecom.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Embeddable
public class UnavailableIntervalEntity {
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    // Optionnel si vous avez besoin d'une relation bidirectionnelle
    @ManyToOne
    @JoinColumn(name = "service_id", insertable = false, updatable = false)
    private Service service;

    public UnavailableInterval toDto() {
        UnavailableInterval dto = new UnavailableInterval();
        dto.setStart(startDateTime);
        dto.setEnd(endDateTime);
        return dto;
    }
}
