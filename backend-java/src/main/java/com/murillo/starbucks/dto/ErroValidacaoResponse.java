package com.murillo.starbucks.dto;

import java.util.List;

/**
 * Resposta de erro de validação (status 422):
 * {"detail": [{"field": "quantity", "message": "A quantidade deve ser pelo menos 1"}]}
 */
public record ErroValidacaoResponse(List<ErroCampo> detail) {

    public record ErroCampo(String field, String message) {
    }
}
