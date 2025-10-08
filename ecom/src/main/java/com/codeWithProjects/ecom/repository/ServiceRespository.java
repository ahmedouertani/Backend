package com.codeWithProjects.ecom.repository;

import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.enums.ServiceStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ServiceRespository extends JpaRepository<Service, Long> {
       List<Service> findByAfficherDans(String afficherDans);
       List<Service> findAllByNomContaining(String nom);
       Optional<Service> findByNom(String nom);
       List<Service> findByCategoryIdAndAfficherDans(Long categoryId, String afficherDans);
       List<Service> findByPrestataireId(Long prestataireId);
       List<Service> findByCategoryId(Long categoryId);
       List<Service> findByStatus(ServiceStatus status);
   
       @Query("SELECT s FROM Service s " +
              "WHERE (:name IS NULL OR LOWER(s.nom) LIKE LOWER(CONCAT('%', :name, '%'))) " +
              "AND (:minPrice IS NULL OR s.prix >= :minPrice) " +
              "AND (:maxPrice IS NULL OR s.prix <= :maxPrice)")
       List<Service> searchByFilters(@Param("name") String name,
                                     @Param("minPrice") Long minPrice,
                                     @Param("maxPrice") Long maxPrice);


                                     @Query(value = "SELECT * FROM service s WHERE :date IN (SELECT unnest(s.unavailable_date_times))", nativeQuery = true)
                                     List<Service> findServicesByUnavailableDate(@Param("date") LocalDateTime date);                              
   }