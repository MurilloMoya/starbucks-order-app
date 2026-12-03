package com.murillo.starbucks.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PedidoRequestTest {

    @Test
    void quantity_quandoOmitida_assumeUm() {
        PedidoRequest pedidoRequest = new PedidoRequest("Murillo", 1, "Grande", null);

        assertThat(pedidoRequest.quantity()).isEqualTo(1);
    }

    @Test
    void quantity_quandoInformada_mantemValor() {
        PedidoRequest pedidoRequest = new PedidoRequest("Murillo", 1, "Grande", 4);

        assertThat(pedidoRequest.quantity()).isEqualTo(4);
    }
}
