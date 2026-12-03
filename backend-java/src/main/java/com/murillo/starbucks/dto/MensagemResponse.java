package com.murillo.starbucks.dto;

/**
 * Resposta com uma mensagem simples: {"detail": "..."}.
 *
 * Usada tanto no sucesso do DELETE quanto nos erros simples (ex.: 404).
 */
public record MensagemResponse(String detail) {
}
