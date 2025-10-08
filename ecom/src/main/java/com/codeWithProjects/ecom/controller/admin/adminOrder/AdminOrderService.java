package com.codeWithProjects.ecom.controller.admin.adminOrder;

import java.util.List;

import com.codeWithProjects.ecom.dto.AnalyticsResponse;
import com.codeWithProjects.ecom.dto.ReservationDto;

public interface AdminOrderService {
    List<ReservationDto> getAllPlacedOrders();
    ReservationDto changeOrderStatus(Long reservationId, String status);
    boolean deleteOrder(Long reservationId);
    AnalyticsResponse calculateAnalytics();
    // Long getTotalEarningsForMonth(int month, int year) ;
    Long getTotalOrdersForMonth(int month, int year);
    AnalyticsResponse calculateAnalyticsForEvents() ;
}
