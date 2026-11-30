package com.murillo.starbucks.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.murillo.starbucks.config.IsoMicrosecondsDateTimeSerializer;
import com.murillo.starbucks.entity.Order;

import java.time.LocalDateTime;

/**
 * Pedido devolvido pela API.
 *
 * Expõe só o product_id (não o objeto Product inteiro): é o que o contrato da API define
 * e evita serializar a entidade e suas relações.
 * Ler o id de um produto LAZY não dispara consulta extra: o Hibernate já sabe o id.
 */
public record OrderResponse(
        Integer id,
        String customerName,
        Integer productId,
        String size,
        Integer quantity,
        @JsonSerialize(using = IsoMicrosecondsDateTimeSerializer.class)
        LocalDateTime createdAt
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getProduct().getId(),
                order.getSize(),
                order.getQuantity(),
                order.getCreatedAt()
        );
    }
}
