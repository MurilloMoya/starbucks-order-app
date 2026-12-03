package com.murillo.starbucks.controller;

import com.murillo.starbucks.dto.ProdutoResponse;
import com.murillo.starbucks.service.ProdutoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Rotas de produtos.
 * O controller só recebe a requisição e delega; a regra fica no service.
 */
@RestController
@RequestMapping("/products")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    // Lista os produtos -> alimenta o dropdown "Produto" do formulário
    @GetMapping
    public List<ProdutoResponse> listarProdutos() {
        return produtoService.listarProdutos();
    }
}
