package com.codeWithProjects.ecom.services.customer.randezvous;


import java.time.LocalTime;
import java.util.List;

import com.codeWithProjects.ecom.dto.RendezVousDto;
import com.codeWithProjects.ecom.enums.OrderStatus;

public interface RendezVousService {
    void prendreRendezVousPublic(RendezVousDto dto);
    void prendreRendezVousAuthentifie(Long userId, RendezVousDto dto);
List<RendezVousDto> getAllRendezVous();
 void updateRendezVousStatus(Long id, OrderStatus status);
 void annulerRendezVous(Long rendezVousId, Long userId);
void updateHeureRendezVous(Long rendezVousId, Long userId, LocalTime nouvelleHeure);
List<RendezVousDto> getRendezVousByUserId(Long userId) ;
}