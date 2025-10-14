package com.codeWithProjects.ecom.repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.codeWithProjects.ecom.entity.Reservation;
import com.codeWithProjects.ecom.enums.OrderStatus;
import java.util.UUID;


@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Reservation findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus);

    List<Reservation> findAllByOrderStatusIn(List<OrderStatus> orderStatusList);

    List <Reservation> findByUserIdAndOrderStatusIn(Long userId, List <OrderStatus> orderStatus);

    Optional<Reservation>findByTrackingId(UUID trackingId);

    List<Reservation>  findByDateBetweenAndOrderStatus(Date startOfMonth ,Date endOfMonth, OrderStatus status );   

    Long countByOrderStatus(OrderStatus status);  
    
    List<Reservation> findByUserId(Long userId);
    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT r FROM Reservation r WHERE LOWER(r.user.nom) LIKE LOWER(CONCAT('%', :name, '%'))")
List<Reservation> searchReservationsPordByUserName(@Param("name") String name);
@Query("SELECT r FROM Reservation r WHERE r.date BETWEEN :startDate AND :endDate")
List<Reservation> findByDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
Boolean existsByServiceId(Long ServiceId);
Boolean findByServiceId(Long serviceId);

}
