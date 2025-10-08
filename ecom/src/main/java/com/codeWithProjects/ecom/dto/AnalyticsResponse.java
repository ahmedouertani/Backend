package com.codeWithProjects.ecom.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsResponse {
    private Long recue;              // → commandes reçues
    private Long annullee;           // → annulées
    private Long acceptee;           // → acceptées
    private Long currentMonthOrders;
    private Long previousMonthOrders;
    private Long currentMonthEarning;
    private Long previousMonthEarning;
    private Long totalYearEarning;  // ✅✅ Ajouté ici

}
