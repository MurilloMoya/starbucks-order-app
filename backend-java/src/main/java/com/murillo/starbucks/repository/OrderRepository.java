package com.murillo.starbucks.repository;

import com.murillo.starbucks.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acesso à tabela "orders".
 */
public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * Apaga o pedido com um único DELETE e devolve quantas linhas foram apagadas (0 ou 1).
     *
     * Por que não findById + delete: entre a busca e a exclusão outra requisição pode apagar
     * o mesmo pedido (ex.: duplo clique na lixeira), e o Hibernate falharia com erro de
     * concorrência. Com um DELETE só, o banco resolve a disputa: um apaga 1 linha, o outro 0.
     */
    @Modifying
    @Query(value = "DELETE FROM orders WHERE id = :id", nativeQuery = true)
    int deleteOrderAndCount(@Param("id") Integer id);
}
