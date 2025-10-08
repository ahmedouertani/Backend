package com.codeWithProjects.ecom.services.customer.randezvous;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.RendezVousDto;
import com.codeWithProjects.ecom.entity.RendezVous;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.repository.RendezVousRepository;
import com.codeWithProjects.ecom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RendezVousServiceImpl implements RendezVousService {

    private final RendezVousRepository rendezVousRepository;
    private final UserRepository userRepository;

    @Override
    public void prendreRendezVousPublic(RendezVousDto dto) {
        LocalTime heureNormale = dto.getHeure().withSecond(0).withNano(0);
    
        List<RendezVous> existingRdv = rendezVousRepository.findByDateAndHeure(dto.getDate(), heureNormale);
    
        boolean dateOccupée = existingRdv.stream()
                .anyMatch(rdv -> rdv.getStatus() != OrderStatus.ANNULLEE);
    
        if (dateOccupée) {
            throw new IllegalArgumentException("Date et heure déjà réservées");
        }
    
        RendezVous rdv = new RendezVous();
        rdv.setNom(dto.getNom());
        rdv.setEmail(dto.getEmail());
        rdv.setTelephone(dto.getTelephone());
        rdv.setDate(dto.getDate());
        rdv.setHeure(heureNormale);
        rdv.setStatus(OrderStatus.ENATTENTE);
        rendezVousRepository.save(rdv);
    }
    @Override
    public void prendreRendezVousAuthentifie(Long userId, RendezVousDto dto) {
        LocalTime heureNormale = dto.getHeure().withSecond(0).withNano(0);
    
        List<RendezVous> existingRdv = rendezVousRepository.findByDateAndHeure(dto.getDate(), heureNormale);

        boolean reservationExistante = existingRdv.stream()
            .anyMatch(rdv -> rdv.getStatus() != null && rdv.getStatus() != OrderStatus.ANNULLEE);
        
        if (reservationExistante) {
            throw new IllegalArgumentException("❌ Cette heure est déjà réservé !");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
    
        RendezVous rdv = new RendezVous();
        rdv.setUser(user);
        rdv.setNom(user.getNom());
        rdv.setEmail(user.getEmail());
        rdv.setTelephone(user.getTelephone());
        rdv.setDate(dto.getDate());
        rdv.setHeure(heureNormale);
        rdv.setStatus(OrderStatus.ENATTENTE); // ✅ Ajouter statut par défaut
        rendezVousRepository.save(rdv);
    }
    
    @Override
    public List<RendezVousDto> getAllRendezVous() {
        List<RendezVous> rendezVousList = rendezVousRepository.findAll();
        
        return rendezVousList.stream()
            .map(rdv -> {
                RendezVousDto dto = new RendezVousDto();
                dto.setId(rdv.getId());
                dto.setNom(rdv.getNom());
                dto.setEmail(rdv.getEmail());
                dto.setTelephone(rdv.getTelephone());
                dto.setDate(rdv.getDate());
                dto.setHeure(rdv.getHeure());
                dto.setStatus(rdv.getStatus()); // ✅ Ajoute cette ligne

                return dto;
            })
            .collect(Collectors.toList());
    }
    
    public void updateRendezVousStatus(Long id, OrderStatus status) {
        RendezVous rdv = rendezVousRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable"));
    
        rdv.setStatus(status);
    
        rendezVousRepository.save(rdv);
    }
    @Override
public void annulerRendezVous(Long rendezVousId, Long userId) {
    RendezVous rdv = rendezVousRepository.findById(rendezVousId)
        .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable"));

    if (rdv.getUser() == null || rdv.getUser().getId()!=(userId)) {
        throw new IllegalArgumentException("Vous n'êtes pas autorisé à annuler ce rendez-vous");
    }

    rdv.setStatus(OrderStatus.ANNULLEE);
    rendezVousRepository.save(rdv);
}
@Override
public void updateHeureRendezVous(Long rendezVousId, Long userId, LocalTime nouvelleHeure) {
    RendezVous rdv = rendezVousRepository.findById(rendezVousId)
        .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable"));

    if (rdv.getUser() == null || rdv.getUser().getId()!=(userId)) {
        throw new IllegalArgumentException("Vous n'êtes pas autorisé à modifier ce rendez-vous");
    }

    if (rdv.getStatus() != OrderStatus.ANNULLEE) {
        throw new IllegalArgumentException("Impossible de modifier un rendez-vous non annulé");
    }

    List<RendezVous> existingRdv = rendezVousRepository.findByDateAndHeure(rdv.getDate(), nouvelleHeure);

    boolean heureOccupée = existingRdv.stream()
            .anyMatch(e -> e.getStatus() != OrderStatus.ANNULLEE && !e.getId().equals(rdv.getId()));

    if (heureOccupée) {
        throw new IllegalArgumentException("Cette nouvelle heure est déjà réservée !");
    }

    rdv.setHeure(nouvelleHeure);
    rdv.setStatus(OrderStatus.ENATTENTE);

    rendezVousRepository.save(rdv);
}
@Override
public List<RendezVousDto> getRendezVousByUserId(Long userId) {
    List<RendezVous> rendezVousList = rendezVousRepository.findByUserId(userId);

    return rendezVousList.stream()
        .map(rdv -> {
            RendezVousDto dto = new RendezVousDto();
            dto.setId(rdv.getId());
            dto.setNom(rdv.getNom());
            dto.setEmail(rdv.getEmail());
            dto.setTelephone(rdv.getTelephone());
            dto.setDate(rdv.getDate());
            dto.setHeure(rdv.getHeure());
            dto.setStatus(rdv.getStatus());
            return dto;
        })
        .collect(Collectors.toList());
}


}