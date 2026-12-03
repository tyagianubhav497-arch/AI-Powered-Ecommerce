package com.celestix.springEcom.model.dto;

import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
        String orderID,
        String customerName,
        String email,
        String status,
        LocalDate orderDate,
        List<OrderItemResponse> items
) {
}
