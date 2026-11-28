package com.murillo.starbucks.controller;

import com.murillo.starbucks.dto.ProductResponse;
import com.murillo.starbucks.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Rotas de produtos. Equivale ao @app.get("/products") do main.py.
 * O controller só recebe a requisição e delega; a regra fica no service.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Lista os produtos -> alimenta o dropdown "Produto" do formulário
    @GetMapping
    public List<ProductResponse> listProducts() {
        return productService.listProducts();
    }
}
