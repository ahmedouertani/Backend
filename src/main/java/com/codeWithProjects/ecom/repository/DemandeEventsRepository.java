package com.codeWithProjects.ecom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.DemandeEvents;
import com.codeWithProjects.ecom.entity.User;

public interface DemandeEventsRepository extends JpaRepository<DemandeEvents, Long> {
    Optional<DemandeEvents> findByServiceIdAndUserId(Long serviceId, Long userId);
    List<DemandeEvents> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    void deleteAllByUser(User user);

}
