package com.celestix.springEcom.model.dto;

public record OrderItemRequest(
   int quantity,
   int productId
) {}
