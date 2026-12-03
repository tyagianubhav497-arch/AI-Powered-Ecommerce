package com.celestix.springEcom.service;

import com.celestix.springEcom.model.Order;
import com.celestix.springEcom.model.OrderItem;
import com.celestix.springEcom.model.Product;
import com.celestix.springEcom.model.dto.OrderItemRequest;
import com.celestix.springEcom.model.dto.OrderItemResponse;
import com.celestix.springEcom.model.dto.OrderRequest;
import com.celestix.springEcom.model.dto.OrderResponse;
import com.celestix.springEcom.repository.OrderRepo;
import com.celestix.springEcom.repository.ProductRepo;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {
    @Autowired
    OrderRepo orderRepo;
    @Autowired
    ProductRepo productRepo;
    @Autowired
    VectorStore vectorStore;

    public OrderResponse placeOrder(OrderRequest orderRequest) {
        Order order = new Order();
        String orderId = "OOID" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setStatus("Placed");
        order.setOrderDate(LocalDate.now());
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemRequest itemReq : orderRequest.items()) {
            Product product = productRepo.findById(itemReq.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            product.setStockQuantity(product.getStockQuantity() - itemReq.quantity());
            productRepo.save(product);

            String filter  = String.format("productId==%s", String.valueOf(itemReq.productId()));
            vectorStore.delete(filter);

            String content = String.format("""
                
                Product Name: %s
                Description: %s
                Brand: %s
                Category: %s
                Price: %.2f
                Release Date: %s
                Available: %s
                Stock: %s
                """,
                    product.getName(),
                    product.getDescription(),
                    product.getBrand(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getReleaseDate(),
                    product.isProductAvailable(),
                    product.getStockQuantity()
            );
            Document document = new Document(
                    UUID.randomUUID().toString(),
                    content,
                    Map.of("productId", String.valueOf(product.getId()))

            );
            vectorStore.add(List.of(document));
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.quantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())))
                    .order(order)
                    .build();
            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);
            Order savedOrder = orderRepo.save(order);

        StringBuilder content = new StringBuilder();
        content.append("Order Summary: \n");
        content.append("Order  ID: ").append(savedOrder.getOrderId()).append("\n");
        content.append("Customer: ").append(savedOrder.getCustomerName()).append("\n");
        content.append("Email: ").append(savedOrder.getEmail()).append("\n");
        content.append("Date: ").append(savedOrder.getOrderDate()).append("\n");
        content.append("Status: ").append(savedOrder.getStatus()).append("\n");
        content.append("Products: \n");

        for(OrderItem orderItem : savedOrder.getOrderItems()) {
            content.append("- ").append(orderItem.getProduct().getName())
                    .append(" x ").append(orderItem.getQuantity())
                    .append(" = ").append(orderItem.getTotalPrice()).append("\n");
        }

        Document document = new Document(
                UUID.randomUUID().toString(),
                content.toString(),
                Map.of("orderId", savedOrder.getOrderId())
        );

        vectorStore.add(List.of(document));

            List<OrderItemResponse> itemResponses = new ArrayList<>();
            for (OrderItem item : order.getOrderItems()) {
                OrderItemResponse orderItemResponse = new OrderItemResponse(
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotalPrice()
                );
                itemResponses.add(orderItemResponse);
            }

            OrderResponse orderResponse = new OrderResponse(
                    savedOrder.getOrderId(),
                    savedOrder.getCustomerName(),
                    savedOrder.getEmail(),
                    savedOrder.getStatus(),
                    savedOrder.getOrderDate(),
                    itemResponses
            );
            return orderResponse;
    }

    public List<OrderResponse> getAllOrderResponses() {
        List<Order> orders = orderRepo.findAll();
        List<OrderResponse> responses = new ArrayList<>();
        for (Order order:orders){
            List<OrderItemResponse> orderItemResponses = new ArrayList<>();
            for(OrderItem item:order.getOrderItems()){
                OrderItemResponse orderItemResponse = new OrderItemResponse(
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotalPrice()
                );
                orderItemResponses.add(orderItemResponse);

            }
            OrderResponse orderResponse = new OrderResponse(
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getEmail(),
                    order.getStatus(),
                    order.getOrderDate(),
                    orderItemResponses
            );
            responses.add(orderResponse);
        }
        return responses;
    }
}
