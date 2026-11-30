package com.murillo.starbucks.dto;

import com.murillo.starbucks.entity.Product;

/**
 * Produto devolvido pela API.
 *
 * Os preços são double aqui (e BigDecimal na entity) porque o contrato da API publica
 * os preços como 15.9; um BigDecimal sairia como 15.90. O cálculo e o armazenamento
 * continuam em BigDecimal, sem erro de arredondamento.
 */
public record ProductResponse(
        Integer id,
        String name,
        double priceSmall,
        double priceMedium,
        double priceLarge
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPriceSmall().doubleValue(),
                product.getPriceMedium().doubleValue(),
                product.getPriceLarge().doubleValue()
        );
    }
}
