package com.murillo.starbucks.dto;

import java.util.List;

/**
 * Resposta de erro de validação (status 422):
 * {"detail": [{"field": "quantity", "message": "A quantidade deve ser pelo menos 1"}]}
 */
public record ValidationErrorResponse(List<FieldErrorDetail> detail) {

    public record FieldErrorDetail(String field, String message) {
    }
}
