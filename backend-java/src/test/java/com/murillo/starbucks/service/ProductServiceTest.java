package com.murillo.starbucks.service;

import com.murillo.starbucks.dto.ProductResponse;
import com.murillo.starbucks.entity.Product;
import com.murillo.starbucks.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void listProducts_convertsEntitiesToResponsesWithDoublePrices() {
        Product product = new Product("Moccha Café",
                new BigDecimal("14.90"), new BigDecimal("17.90"), new BigDecimal("20.90"));
        ReflectionTestUtils.setField(product, "id", 6);
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<ProductResponse> products = productService.listProducts();

        assertThat(products).containsExactly(
                new ProductResponse(6, "Moccha Café", 14.9, 17.9, 20.9));
    }

    @Test
    void listProducts_withNoProducts_returnsEmptyList() {
        when(productRepository.findAll()).thenReturn(List.of());

        assertThat(productService.listProducts()).isEmpty();
    }
}
