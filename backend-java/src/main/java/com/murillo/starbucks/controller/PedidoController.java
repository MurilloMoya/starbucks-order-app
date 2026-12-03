package com.murillo.starbucks.controller;

import com.murillo.starbucks.dto.MensagemResponse;
import com.murillo.starbucks.dto.PedidoRequest;
import com.murillo.starbucks.dto.PedidoResponse;
import com.murillo.starbucks.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotas de pedidos: criar (POST /orders) e excluir (DELETE /orders/{order_id}).
 *
 * Os dois métodos devolvem 200 (padrão do Spring).
 * Por convenção REST um POST de criação devolveria 201, mas o contrato da API
 * já publicado define 200 e foi mantido para não quebrar clientes.
 */
@RestController
@RequestMapping("/orders")
public class PedidoController {

    private static final String PEDIDO_REMOVIDO = "Pedido removido com sucesso";

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Cria um pedido -> dispara quando clica em "Adicionar ao pedido"
    // @Valid aplica as regras do PedidoRequest antes de entrar no método.
    @PostMapping
    public PedidoResponse criarPedido(@Valid @RequestBody PedidoRequest pedidoRequest) {
        return pedidoService.criarPedido(pedidoRequest);
    }

    // Deleta um pedido -> dispara quando clica na lixeira
    @DeleteMapping("/{order_id}")
    public MensagemResponse excluirPedido(@PathVariable("order_id") Integer pedidoId) {
        pedidoService.excluirPedido(pedidoId);
        return new MensagemResponse(PEDIDO_REMOVIDO);
    }
}
