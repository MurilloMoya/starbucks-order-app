package com.murillo.starbucks.service;

import com.murillo.starbucks.dto.ProductResponse;
import com.murillo.starbucks.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de produtos.
 *
 * O repository chega pelo construtor (injeção de dependência): quem cria e entrega
 * a instância é o Spring, e o teste pode passar um mock no lugar.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Lista os produtos ordenados por id. Sem ORDER BY o PostgreSQL não garante a ordem
     * (ela pode mudar depois de um UPDATE), e o dropdown do front mudaria de ordem.
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts() {
        return productRepository.findAll(Sort.by("id")).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
