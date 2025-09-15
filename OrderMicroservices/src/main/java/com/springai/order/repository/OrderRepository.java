package com.springai.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.springai.order.model.*;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
