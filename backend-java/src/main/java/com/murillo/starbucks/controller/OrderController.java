package com.murillo.starbucks.controller;

import com.murillo.starbucks.dto.DetailResponse;
import com.murillo.starbucks.dto.OrderCreateRequest;
import com.murillo.starbucks.dto.OrderResponse;
import com.murillo.starbucks.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de pedidos. Equivale ao @app.post("/orders") e @app.delete("/orders/{order_id}") do main.py.
 *
 * Os dois métodos devolvem 200 (padrão do Spring), igual ao FastAPI.
 * Por convenção REST um POST de criação devolveria 201, mas aqui o contrato
 * precisa ficar idêntico ao da versão em Python.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final String ORDER_REMOVED = "Pedido removido com sucesso";

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Cria um pedido -> dispara quando clica em "Adicionar ao pedido"
    // @Valid aplica as regras do OrderCreateRequest antes de entrar no método.
    @PostMapping
    public OrderResponse createOrder(@Valid @RequestBody OrderCreateRequest request) {
        return orderService.createOrder(request);
    }

    // Deleta um pedido -> dispara quando clica na lixeira
    @DeleteMapping("/{order_id}")
    public DetailResponse deleteOrder(@PathVariable("order_id") Integer orderId) {
        orderService.deleteOrder(orderId);
        return new DetailResponse(ORDER_REMOVED);
    }
}
