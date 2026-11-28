package com.murillo.starbucks.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST /orders. Equivale ao schemas.OrderCreate do Python.
 *
 * As anotações são as regras de validação (Bean Validation). Se alguma falhar,
 * o controller nem é executado e a API responde 422, como o Pydantic faria.
 * Os valores de "size" são exatamente os que o <select> do index.html envia.
 */
public record OrderCreateRequest(

        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 50, message = "O nome do cliente deve ter no máximo 50 caracteres")
        String customerName,

        @NotNull(message = "O produto é obrigatório")
        Integer productId,

        @NotNull(message = "O tamanho é obrigatório")
        @Pattern(regexp = "Pequeno|Médio|Grande", message = "O tamanho deve ser Pequeno, Médio ou Grande")
        String size,

        @Min(value = 1, message = "A quantidade deve ser pelo menos 1")
        Integer quantity
) {

    /** Valor padrão de quantity, igual ao "quantity: int = 1" do Python. */
    private static final int DEFAULT_QUANTITY = 1;

    // Construtor compacto do record: roda antes de os campos serem atribuídos.
    public OrderCreateRequest {
        if (quantity == null) {
            quantity = DEFAULT_QUANTITY;
        }
    }
}
