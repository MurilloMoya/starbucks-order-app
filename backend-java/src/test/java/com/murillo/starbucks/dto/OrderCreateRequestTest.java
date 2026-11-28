package com.murillo.starbucks.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderCreateRequestTest {

    @Test
    void quantity_whenOmitted_defaultsToOne() {
        OrderCreateRequest request = new OrderCreateRequest("Murillo", 1, "Grande", null);

        assertThat(request.quantity()).isEqualTo(1);
    }

    @Test
    void quantity_whenInformed_keepsValue() {
        OrderCreateRequest request = new OrderCreateRequest("Murillo", 1, "Grande", 4);

        assertThat(request.quantity()).isEqualTo(4);
    }
}
