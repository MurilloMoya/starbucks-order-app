package com.murillo.starbucks.service;

import com.murillo.starbucks.dao.PedidoDAO;
import com.murillo.starbucks.dao.ProdutoDAO;
import com.murillo.starbucks.dto.PedidoRequest;
import com.murillo.starbucks.dto.PedidoResponse;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.model.Pedido;
import com.murillo.starbucks.model.Produto;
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
 * Testes unitários: os DAOs são "mocks" (dublês controlados pelo teste),
 * então nenhum banco é usado. Só a regra de negócio do PedidoService é testada.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoDAO pedidoDAO;

    @Mock
    private ProdutoDAO produtoDAO;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void criarPedido_comProdutoExistente_salvaPedidoERetornaResposta() {
        Produto produto = produtoComId(2);
        when(produtoDAO.findById(2)).thenReturn(Optional.of(produto));
        when(pedidoDAO.save(any(Pedido.class))).thenAnswer(invocation -> {
            // simula o que o banco faz no INSERT: gera o id e o created_at
            Pedido pedido = invocation.getArgument(0);
            ReflectionTestUtils.setField(pedido, "id", 10);
            ReflectionTestUtils.setField(pedido, "createdAt", LocalDateTime.of(2026, 11, 28, 15, 30));
            return pedido;
        });

        PedidoResponse pedidoResponse = pedidoService.criarPedido(
                new PedidoRequest("Murillo", 2, "Médio", 3));

        ArgumentCaptor<Pedido> pedidoSalvo = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoDAO).save(pedidoSalvo.capture());
        assertThat(pedidoSalvo.getValue().getProduct()).isSameAs(produto);

        assertThat(pedidoResponse).isEqualTo(new PedidoResponse(
                10, "Murillo", 2, "Médio", 3, LocalDateTime.of(2026, 11, 28, 15, 30)));
    }

    @Test
    void criarPedido_comProdutoInexistente_lancaNaoEncontradoENaoSalva() {
        when(produtoDAO.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.criarPedido(
                new PedidoRequest("Murillo", 999, "Grande", 1)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Produto não encontrado");

        verify(pedidoDAO, never()).save(any());
    }

    @Test
    void excluirPedido_quandoUmaLinhaEhExcluida_funciona() {
        when(pedidoDAO.excluirPorId(5)).thenReturn(1);

        pedidoService.excluirPedido(5);

        verify(pedidoDAO).excluirPorId(5);
    }

    @Test
    void excluirPedido_quandoNenhumaLinhaEhExcluida_lancaNaoEncontrado() {
        when(pedidoDAO.excluirPorId(5)).thenReturn(0);

        assertThatThrownBy(() -> pedidoService.excluirPedido(5))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Pedido não encontrado");
    }

    private static Produto produtoComId(int id) {
        Produto produto = new Produto("Frappuccino Pistache",
                new BigDecimal("16.90"), new BigDecimal("19.90"), new BigDecimal("22.90"));
        // o id normalmente é gerado pelo banco; no teste unitário colocamos à mão
        ReflectionTestUtils.setField(produto, "id", id);
        return produto;
    }
}
