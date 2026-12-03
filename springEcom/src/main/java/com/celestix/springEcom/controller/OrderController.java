package com.celestix.springEcom.controller;

import com.celestix.springEcom.model.dto.OrderRequest;
import com.celestix.springEcom.model.dto.OrderResponse;
import com.celestix.springEcom.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api")
@CrossOrigin
public class OrderController {
    @Autowired
    OrderService service;

    @PostMapping("orders/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest){
        OrderResponse response = service.placeOrder(orderRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @GetMapping("orders")
    public ResponseEntity<List<OrderResponse>> getAllProducts(){
        List<OrderResponse> responses = service.getAllOrderResponses();
        return new ResponseEntity<>(responses,HttpStatus.OK);

    }
}
