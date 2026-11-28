package com.murillo.starbucks.exception;

/**
 * Lançada quando um produto ou pedido não existe.
 * Equivale ao "raise HTTPException(status_code=404, detail=...)" do Python,
 * mas sem misturar HTTP no service: quem traduz para 404 é o GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
