package com.codeWithProjects.ecom.services.admin.copon;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.codeWithProjects.ecom.dto.CoponDto;

import com.codeWithProjects.ecom.entity.Copon;
import com.codeWithProjects.ecom.enums.ServiceStatus;
import com.codeWithProjects.ecom.exeptions.ValidationExeption;
import com.codeWithProjects.ecom.repository.CoponRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j

@RequiredArgsConstructor
public class AdminCoponServiceImpl implements AdminCoponService {

    private final CoponRepository coponRepository;

    
    public Copon createCopon(Copon copon) {
        if (coponRepository.existsByCode(copon.getCode())) {
            throw new ValidationExeption("Copon code already exists");
        }
        return coponRepository.save(copon);
    }

    
    public List<Copon> getAllCopons() {
        return coponRepository.findAll();
    }

    public boolean deleteCopon(Long coponId) {
    if (coponId == null) return false;
    
    try {
        Copon copon = coponRepository.findById(coponId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        
        coponRepository.delete(copon);
        return true;
    } catch (Exception e) {
        log.error("Error deleting order", e);
        return false;
    }
}
@Override
public boolean updateStatus(Long id, ServiceStatus status) {
    Optional<Copon> optionalCopon = coponRepository.findById(id);

    if (optionalCopon.isPresent()) {
        Copon copon = optionalCopon.get();

        // 🔵 Plus aucune vérification sur les réservations.
        copon.setStatus(status);
        coponRepository.save(copon);
        return true;
    }

    return false;
}

public CoponDto updateCopon(Long coponId, CoponDto coponDto) throws IOException {
    Optional<Copon> optional = coponRepository.findById(coponId);
    if (optional.isPresent()) {
        Copon copon = optional.get();

        copon.setName(coponDto.getName());
        copon.setCode(coponDto.getCode());
        copon.setDiscount(coponDto.getDiscount());
        copon.setExpirationDate(coponDto.getExpirationDate());
        copon.setDescription(coponDto.getDescription());

        if (coponDto.getImg() != null && !coponDto.getImg().isEmpty()) {
            byte[] imgBytes = coponDto.getImg().getBytes();
            copon.setImg(imgBytes);
        }
        copon.setMontantReservationExiges(coponDto.getMontantReservationExiges());

        return coponRepository.save(copon).getDto();
    }
    return null;
}

}
