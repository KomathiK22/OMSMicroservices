package com.springai.order.controller;

import org.springframework.web.bind.annotation.*;

import com.springai.order.model.Order;
import com.springai.order.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/Orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<Order> getOrders() {
        return service.getAllOrders();
    }

    @PostMapping
    public Order createOrder(@RequestBody Order Order) {
        return service.saveOrder(Order);
    }
}
