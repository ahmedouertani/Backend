package com.codeWithProjects.ecom.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeWithProjects.ecom.entity.RendezVous;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
boolean existsByDateAndHeure(LocalDate date, LocalTime heure);
List<RendezVous> findByDateAndHeure(LocalDate date, LocalTime heure);
List<RendezVous> findByUserId(Long userId);

}