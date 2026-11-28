package com.murillo.starbucks.dto;

/**
 * Resposta com uma mensagem simples: {"detail": "..."}.
 *
 * É o mesmo formato que o FastAPI usa, tanto no sucesso do DELETE
 * quanto nos erros do HTTPException (ex.: 404).
 */
public record DetailResponse(String detail) {
}
