package com.murillo.starbucks.service;

import com.murillo.starbucks.dto.OrderCreateRequest;
import com.murillo.starbucks.dto.OrderResponse;
import com.murillo.starbucks.entity.Order;
import com.murillo.starbucks.entity.Product;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.repository.OrderRepository;
import com.murillo.starbucks.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negócio de pedidos.
 *
 * O @Transactional faz o papel do db.commit() do Python: se o método terminar bem,
 * o Spring confirma a transação; se lançar exceção, desfaz tudo (rollback).
 */
@Service
public class OrderService {

    static final String PRODUCT_NOT_FOUND = "Produto não encontrado";
    static final String ORDER_NOT_FOUND = "Pedido não encontrado";

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_NOT_FOUND));

        Order newOrder = new Order(
                request.customerName(),
                product,
                request.size(),
                request.quantity()
        );

        Order savedOrder = orderRepository.save(newOrder);
        return OrderResponse.from(savedOrder);
    }

    @Transactional
    public void deleteOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(ORDER_NOT_FOUND));

        orderRepository.delete(order);
    }
}
