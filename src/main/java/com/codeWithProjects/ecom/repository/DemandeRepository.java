package com.codeWithProjects.ecom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.codeWithProjects.ecom.entity.Demande;


@Repository
public interface DemandeRepository extends JpaRepository<Demande, Long> {

    Optional<Demande> findByServiceIdAndUserId(Long serviceId,  Long userId);
    List<Demande> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    int countByUserId(Long userId);
    boolean existsByUserIdAndServiceId(Long userId, Long serviceId);


}
