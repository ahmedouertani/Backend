package com.codeWithProjects.ecom.controller.admin.adminOrder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import com.codeWithProjects.ecom.dto.AnalyticsResponse;
import com.codeWithProjects.ecom.dto.ReservationDto;
import com.codeWithProjects.ecom.entity.Reservation;
import com.codeWithProjects.ecom.entity.ReservationEvents;
import com.codeWithProjects.ecom.enums.OrderStatus;
import com.codeWithProjects.ecom.repository.ReservationEventsRepository;
import com.codeWithProjects.ecom.repository.ReservationRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@Slf4j

@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {


    private final ReservationRepository reservationRepository;

    @Override
    public List<ReservationDto> getAllPlacedOrders() {
        List<Reservation> orderList = reservationRepository.findAllByOrderStatusIn(
                List.of(OrderStatus.ENATTENTE, OrderStatus.ANNULLEE, OrderStatus.ACCEPTER));
                
        return orderList.stream().map(Reservation::getResevationDto).collect(Collectors.toList());
    }


    @Override
    public ReservationDto changeOrderStatus(Long reservationId, String status) {
        Optional<Reservation> optionalOrder = reservationRepository.findById(reservationId);
        if (optionalOrder.isPresent()) {
            Reservation order = optionalOrder.get();
            if (Objects.equals(status, "Annullee")) {
                order.setOrderStatus(OrderStatus.ANNULLEE);
            } else if (Objects.equals(status, "Acceptee")) {
                order.setOrderStatus(OrderStatus.ACCEPTER);
            } else {
                throw new IllegalArgumentException("Invalid status value");
            }
            return reservationRepository.save(order).getResevationDto();
        }
        return null;
    }
    @Override
    public AnalyticsResponse calculateAnalytics() {
        LocalDate currentDate = LocalDate.now();
        LocalDate previousMonthDate = currentDate.minusMonths(1);
    
        Long currentMonthOrders = getTotalOrdersForMonth(currentDate.getMonthValue(), currentDate.getYear());
        Long previousMonthOrders = getTotalOrdersForMonth(previousMonthDate.getMonthValue(), previousMonthDate.getYear());
    
        Long recue = reservationRepository.countByOrderStatus(OrderStatus.ENATTENTE);
        Long annullee = reservationRepository.countByOrderStatus(OrderStatus.ANNULLEE);
        Long accepter = reservationRepository.countByOrderStatus(OrderStatus.ACCEPTER);
    
        return new AnalyticsResponse(recue, annullee, accepter, currentMonthOrders, previousMonthOrders, null, null, null);
        // 👆 ajout d'un dernier "null" pour totalYearEarning
    }
    
    
    
    
    @Override
    public Long getTotalOrdersForMonth(int month, int year) {
        List<Reservation> allReservations = reservationRepository.findAll();
        
        return allReservations.stream()
            .filter(r -> r.getDate() != null)
            .filter(r -> r.getDate().getYear() == year && r.getDate().getMonthValue() == month)
            .count();
    }
    

    // public Long getTotalEarningsForMonth(int month, int year) {
    //     Calendar calendar = Calendar.getInstance();
    //     calendar.set(Calendar.YEAR, year);
    //     calendar.set(Calendar.MONTH, month - 1);
    //     calendar.set(Calendar.DAY_OF_MONTH, 1);
    //     calendar.set(Calendar.HOUR_OF_DAY, 0);
    //     calendar.set(Calendar.MINUTE, 0);
    //     calendar.set(Calendar.SECOND, 0);
    
    //     Date startOfMonth = calendar.getTime();
    
    //     // Move the calendar to the end of the specified month
    //     calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
    //     calendar.set(Calendar.HOUR_OF_DAY, 23);
    //     calendar.set(Calendar.MINUTE, 59);
    //     calendar.set(Calendar.SECOND, 59);
    
    //     Date endOfMonth = calendar.getTime();
    
    //     List<Reservation> reservations = reservationRepository.findByDateBetweenAndOrderStatus(startOfMonth, endOfMonth, OrderStatus.ACCEPTER);
    
    //     Long sum=0L;

    //     for(Reservation reservation:reservations){
    //         sum += reservation.getTotal(); // ou getMontantTotal(), getPrix(), etc.
    //     }
    //     return sum;

    //         }

    @Override
    public boolean deleteOrder(Long reservationId) {
        if (reservationId == null) return false;
        try {
            Reservation reservation = reservationRepository.findById(reservationId)
                    .orElseThrow(() -> new EntityNotFoundException("Reservation not found"));
            reservationRepository.delete(reservation);
            return true;
        } catch (Exception e) {
            log.error("Error deleting Reservation", e);
            return false;
        }
    }



    private final ReservationEventsRepository reservationEventsRepository; // ✅
    public AnalyticsResponse calculateAnalyticsForEvents() {
        LocalDate today = LocalDate.now();
    
        LocalDateTime startCurrentMonth = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endCurrentMonth = today.withDayOfMonth(today.lengthOfMonth()).atTime(23, 59, 59);
    
        LocalDate previousMonthDate = today.minusMonths(1);
        LocalDateTime startPreviousMonth = previousMonthDate.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endPreviousMonth = previousMonthDate.withDayOfMonth(previousMonthDate.lengthOfMonth()).atTime(23, 59, 59);
    
        LocalDateTime startOfYear = today.withDayOfYear(1).atStartOfDay();
        LocalDateTime endOfYear = today.withMonth(12).withDayOfMonth(31).atTime(23, 59, 59);
    
        List<ReservationEvents> currentMonthReservations = reservationEventsRepository.findByDateRangeAndStatus(startCurrentMonth, endCurrentMonth, OrderStatus.ACCEPTER);
        List<ReservationEvents> previousMonthReservations = reservationEventsRepository.findByDateRangeAndStatus(startPreviousMonth, endPreviousMonth, OrderStatus.ACCEPTER);
        List<ReservationEvents> yearReservations = reservationEventsRepository.findByDateRangeAndStatus(startOfYear, endOfYear, OrderStatus.ACCEPTER);
    
        Long currentEarnings = currentMonthReservations.stream().mapToLong(r -> r.getPrix() != null ? r.getPrix() : 0L).sum();
        Long previousEarnings = previousMonthReservations.stream().mapToLong(r -> r.getPrix() != null ? r.getPrix() : 0L).sum();
        Long totalEarningsYear = yearReservations.stream().mapToLong(r -> r.getPrix() != null ? r.getPrix() : 0L).sum();
    
        Long enAttente = reservationEventsRepository.countByOrderStatus(OrderStatus.ENATTENTE);
        Long annulees = reservationEventsRepository.countByOrderStatus(OrderStatus.ANNULLEE);
        Long acceptees = reservationEventsRepository.countByOrderStatus(OrderStatus.ACCEPTER);
    
        return new AnalyticsResponse(enAttente, annulees, acceptees, null, null, currentEarnings, previousEarnings, totalEarningsYear);
    }
    

    }

