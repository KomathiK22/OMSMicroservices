package com.springai.order.service;

import org.springframework.stereotype.Service;

import com.springai.order.model.*;
import com.springai.order.repository.*;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    public Order saveProduct(Order orderID) {
        return repository.save(orderID);
    }
}
