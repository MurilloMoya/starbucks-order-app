package com.murillo.starbucks.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.murillo.starbucks.config.IsoMicrosecondsDateTimeSerializer;
import com.murillo.starbucks.model.Pedido;

import java.time.LocalDateTime;

/**
 * Pedido devolvido pela API.
 *
 * Expõe só o product_id (não o objeto Produto inteiro): é o que o contrato da API define
 * e evita serializar a entidade e suas relações.
 * Ler o id de um produto LAZY não dispara consulta extra: o Hibernate já sabe o id.
 */
public record PedidoResponse(
        Integer id,
        String customerName,
        Integer productId,
        String size,
        Integer quantity,
        @JsonSerialize(using = IsoMicrosecondsDateTimeSerializer.class)
        LocalDateTime createdAt
) {

    public static PedidoResponse from(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCustomerName(),
                pedido.getProduct().getId(),
                pedido.getSize(),
                pedido.getQuantity(),
                pedido.getCreatedAt()
        );
    }
}
