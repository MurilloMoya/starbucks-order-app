package com.murillo.starbucks.repository;

import com.murillo.starbucks.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela "orders". Equivale ao db.query(models.Order) do Python.
 */
public interface OrderRepository extends JpaRepository<Order, Integer> {
}
