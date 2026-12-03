package com.murillo.starbucks.dao;

import com.murillo.starbucks.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela "products".
 *
 * Só a interface basta: o Spring Data gera a implementação com findAll(), findById() etc.
 */
public interface ProdutoDAO extends JpaRepository<Produto, Integer> {
}
