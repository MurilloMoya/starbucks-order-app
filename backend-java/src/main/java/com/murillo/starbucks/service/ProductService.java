package com.murillo.starbucks.service;

import com.murillo.starbucks.dto.ProductResponse;
import com.murillo.starbucks.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio de produtos.
 *
 * O repository chega pelo construtor (injeção de dependência): é o equivalente
 * ao "db: Session = Depends(get_db)" do FastAPI, só que resolvido pelo Spring.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts() {
        return productRepository.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }
}
