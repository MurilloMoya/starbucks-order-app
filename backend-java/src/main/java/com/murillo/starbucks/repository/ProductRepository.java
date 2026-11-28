package com.murillo.starbucks.repository;

import com.murillo.starbucks.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela "products".
 *
 * Só a interface basta: o Spring Data gera a implementação com findAll(), findById() etc.
 * Equivale ao db.query(models.Product) do Python.
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {
}
