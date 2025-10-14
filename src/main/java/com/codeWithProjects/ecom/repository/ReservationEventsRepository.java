package com.codeWithProjects.ecom.repository;


import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.entity.Service;
import com.codeWithProjects.ecom.entity.User;
import com.codeWithProjects.ecom.enums.OrderStatus;

@Repository
public interface ReservationEventsRepository extends JpaRepository<ReservationEvents, Long> {
    List<ReservationEvents> findByUserIdAndOrderStatus(Long userId, OrderStatus status);
    List<ReservationEvents> findByUserId(Long userId);
    Optional<ReservationEvents> findByIdAndUserId(Long id, Long userId);
    @Query("SELECT r FROM ReservationEvents r WHERE LOWER(r.user.nom) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ReservationEvents> searchReservationsByUserName(@Param("name") String name);
    List<ReservationEvents> findAllByUserId(Long userId);
    void deleteByIdAndUserId(Long id, Long userId);
    List<ReservationEvents> findByServiceId(Long serviceId);
    @Query("SELECT r FROM ReservationEvents r WHERE r.service.id = :serviceId AND r.date = :date")
    List<ReservationEvents> findByServiceIdAndDate(@Param("serviceId") Long serviceId, @Param("date") LocalDateTime date);
    void deleteAllByService(Service service);
    void deleteAllByUser(User user);

    
    
    Long countByOrderStatus(OrderStatus status);

    @Query("SELECT SUM(r.prix) FROM ReservationEvents r WHERE r.date BETWEEN :startDate AND :endDate AND r.orderStatus = :status")
    Long sumPrixByDateRangeAndStatus(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("status") OrderStatus status
    );

    @Query("SELECT COUNT(r) FROM ReservationEvents r WHERE r.date BETWEEN :startDate AND :endDate AND r.orderStatus = :status")
    Long countReservationByDateRangeAndStatus(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("status") OrderStatus status
    );

            @Query("SELECT r FROM ReservationEvents r WHERE r.date BETWEEN :startDate AND :endDate")
            List<ReservationEvents> findByDateBetween(
                @Param("startDate") Date startDate,
                @Param("endDate") Date endDate
            );
        
            @Query("SELECT r FROM ReservationEvents r WHERE r.date BETWEEN :startDate AND :endDate AND r.orderStatus = :status")
            List<ReservationEvents> findByDateBetweenAndOrderStatus(
                @Param("startDate") Date startDate,
                @Param("endDate") Date endDate,
                @Param("status") OrderStatus status
            );
        
            @Query("SELECT r FROM ReservationEvents r WHERE r.date BETWEEN :startDate AND :endDate AND r.orderStatus = :status")
            List<ReservationEvents> findByDateRangeAndStatus(
                @Param("startDate") LocalDateTime startDate,
                @Param("endDate") LocalDateTime endDate,
                @Param("status") OrderStatus status
            );

            Boolean existsByServiceId(Long ServiceId);

            }
