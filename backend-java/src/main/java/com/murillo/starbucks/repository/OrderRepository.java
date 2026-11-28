package com.murillo.starbucks.repository;

import com.murillo.starbucks.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela "orders".
 */
public interface OrderRepository extends JpaRepository<Order, Integer> {
}
