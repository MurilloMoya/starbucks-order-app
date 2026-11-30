package com.murillo.starbucks.service;

import com.murillo.starbucks.dto.ProductResponse;
import com.murillo.starbucks.entity.Product;
import com.murillo.starbucks.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    /** A lista precisa vir sempre na mesma ordem (por id), para o dropdown do front não mudar. */
    private static final Sort BY_ID = Sort.by("id");

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void listProducts_returnsProductsOrderedByIdWithDoublePrices() {
        when(productRepository.findAll(BY_ID)).thenReturn(List.of(
                productWithId(1, "Frappuccino Avelã", "15.90", "18.90", "21.90"),
                productWithId(6, "Moccha Café", "14.90", "17.90", "20.90")));

        List<ProductResponse> products = productService.listProducts();

        assertThat(products).containsExactly(
                new ProductResponse(1, "Frappuccino Avelã", 15.9, 18.9, 21.9),
                new ProductResponse(6, "Moccha Café", 14.9, 17.9, 20.9));
    }

    @Test
    void listProducts_withNoProducts_returnsEmptyList() {
        when(productRepository.findAll(BY_ID)).thenReturn(List.of());

        assertThat(productService.listProducts()).isEmpty();
    }

    private static Product productWithId(int id, String name, String small, String medium, String large) {
        Product product = new Product(name, new BigDecimal(small), new BigDecimal(medium), new BigDecimal(large));
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
