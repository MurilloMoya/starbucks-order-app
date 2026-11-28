package com.murillo.starbucks.dto;

import com.murillo.starbucks.entity.Product;

/**
 * Produto devolvido pela API. Equivale ao schemas.ProductOut do Python.
 *
 * Os preços são double aqui (e BigDecimal na entity) para o JSON sair igual ao do Python:
 * o Pydantic declara "float" e devolve 15.9; um BigDecimal sairia como 15.90.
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
