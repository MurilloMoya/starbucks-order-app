package com.murillo.starbucks.service;

import com.murillo.starbucks.dao.PedidoDAO;
import com.murillo.starbucks.dao.ProdutoDAO;
import com.murillo.starbucks.dto.PedidoRequest;
import com.murillo.starbucks.dto.PedidoResponse;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.model.Pedido;
import com.murillo.starbucks.model.Produto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negócio de pedidos.
 *
 * O @Transactional controla a transação: se o método terminar bem,
 * o Spring confirma a transação; se lançar exceção, desfaz tudo (rollback).
 */
@Service
public class PedidoService {

    static final String PRODUTO_NAO_ENCONTRADO = "Produto não encontrado";
    static final String PEDIDO_NAO_ENCONTRADO = "Pedido não encontrado";

    private final PedidoDAO pedidoDAO;
    private final ProdutoDAO produtoDAO;

    public PedidoService(PedidoDAO pedidoDAO, ProdutoDAO produtoDAO) {
        this.pedidoDAO = pedidoDAO;
        this.produtoDAO = produtoDAO;
    }

    @Transactional
    public PedidoResponse criarPedido(PedidoRequest pedidoRequest) {
        Produto produto = produtoDAO.findById(pedidoRequest.productId())
                .orElseThrow(() -> new ResourceNotFoundException(PRODUTO_NAO_ENCONTRADO));

        Pedido novoPedido = new Pedido(
                pedidoRequest.customerName(),
                produto,
                pedidoRequest.size(),
                pedidoRequest.quantity()
        );

        Pedido pedidoSalvo = pedidoDAO.save(novoPedido);
        return PedidoResponse.from(pedidoSalvo);
    }

    @Transactional
    public void excluirPedido(Integer pedidoId) {
        int linhasExcluidas = pedidoDAO.excluirPorId(pedidoId);
        if (linhasExcluidas == 0) {
            throw new ResourceNotFoundException(PEDIDO_NAO_ENCONTRADO);
        }
    }
}
