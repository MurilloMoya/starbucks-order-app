package com.murillo.starbucks.dto;

import com.murillo.starbucks.model.Produto;

/**
 * Produto devolvido pela API.
 *
 * Os preços são double aqui (e BigDecimal na entidade Produto) porque o contrato da API publica
 * os preços como 15.9; um BigDecimal sairia como 15.90. O cálculo e o armazenamento
 * continuam em BigDecimal, sem erro de arredondamento.
 */
public record ProdutoResponse(
        Integer id,
        String name,
        double priceSmall,
        double priceMedium,
        double priceLarge
) {

    public static ProdutoResponse from(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getName(),
                produto.getPriceSmall().doubleValue(),
                produto.getPriceMedium().doubleValue(),
                produto.getPriceLarge().doubleValue()
        );
    }
}
