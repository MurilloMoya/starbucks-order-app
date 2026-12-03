package com.murillo.starbucks.service;

import com.murillo.starbucks.dao.ProdutoDAO;
import com.murillo.starbucks.dto.ProdutoResponse;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de produtos.
 *
 * O DAO chega pelo construtor (injeção de dependência): quem cria e entrega
 * a instância é o Spring, e o teste pode passar um mock no lugar.
 */
@Service
public class ProdutoService {

    private final ProdutoDAO produtoDAO;

    public ProdutoService(ProdutoDAO produtoDAO) {
        this.produtoDAO = produtoDAO;
    }

    /**
     * Lista os produtos ordenados por id. Sem ORDER BY o PostgreSQL não garante a ordem
     * (ela pode mudar depois de um UPDATE), e o dropdown do front mudaria de ordem.
     */
    @Transactional(readOnly = true)
    public List<ProdutoResponse> listarProdutos() {
        return produtoDAO.findAll(Sort.by("id")).stream()
                .map(ProdutoResponse::from)
                .toList();
    }
}
