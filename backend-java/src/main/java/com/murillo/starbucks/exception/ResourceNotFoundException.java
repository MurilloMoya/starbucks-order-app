package com.murillo.starbucks.exception;

/**
 * Lançada quando um produto ou pedido não existe.
 * O service não conhece HTTP: quem traduz esta exceção para 404 é o GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
