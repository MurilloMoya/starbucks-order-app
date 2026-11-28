package com.murillo.starbucks.service;

import com.murillo.starbucks.dto.OrderCreateRequest;
import com.murillo.starbucks.dto.OrderResponse;
import com.murillo.starbucks.entity.Order;
import com.murillo.starbucks.entity.Product;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.repository.OrderRepository;
import com.murillo.starbucks.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários: os repositories são "mocks" (dublês controlados pelo teste),
 * então nenhum banco é usado. Só a regra de negócio do OrderService é testada.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_withExistingProduct_savesOrderAndReturnsResponse() {
        Product product = productWithId(2);
        when(productRepository.findById(2)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            // simula o que o banco faz no INSERT: gera o id e o created_at
            Order order = invocation.getArgument(0);
            ReflectionTestUtils.setField(order, "id", 10);
            ReflectionTestUtils.setField(order, "createdAt", LocalDateTime.of(2026, 11, 28, 15, 30));
            return order;
        });

        OrderResponse response = orderService.createOrder(
                new OrderCreateRequest("Murillo", 2, "Médio", 3));

        ArgumentCaptor<Order> savedOrder = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(savedOrder.capture());
        assertThat(savedOrder.getValue().getProduct()).isSameAs(product);

        assertThat(response).isEqualTo(new OrderResponse(
                10, "Murillo", 2, "Médio", 3, LocalDateTime.of(2026, 11, 28, 15, 30)));
    }

    @Test
    void createOrder_withUnknownProduct_throwsNotFoundAndDoesNotSave() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(
                new OrderCreateRequest("Murillo", 999, "Grande", 1)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Produto não encontrado");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void deleteOrder_withExistingOrder_deletesIt() {
        Order order = new Order("Murillo", productWithId(1), "Pequeno", 1);
        when(orderRepository.findById(5)).thenReturn(Optional.of(order));

        orderService.deleteOrder(5);

        verify(orderRepository).delete(order);
    }

    @Test
    void deleteOrder_withUnknownOrder_throwsNotFoundAndDoesNotDelete() {
        when(orderRepository.findById(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder(5))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Pedido não encontrado");

        verify(orderRepository, never()).delete(any());
    }

    private static Product productWithId(int id) {
        Product product = new Product("Frappuccino Pistache",
                new BigDecimal("16.90"), new BigDecimal("19.90"), new BigDecimal("22.90"));
        // o id normalmente é gerado pelo banco; no teste unitário colocamos à mão
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
