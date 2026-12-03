package com.murillo.starbucks.service;

import com.murillo.starbucks.dao.ProdutoDAO;
import com.murillo.starbucks.dto.ProdutoResponse;
import com.murillo.starbucks.model.Produto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    /** A lista precisa vir sempre na mesma ordem (por id), para o dropdown do front não mudar. */
    private static final Sort BY_ID = Sort.by("id");

    @Mock
    private ProdutoDAO produtoDAO;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void listarProdutos_retornaProdutosOrdenadosPorIdComPrecosDouble() {
        when(produtoDAO.findAll(BY_ID)).thenReturn(List.of(
                produtoComId(1, "Frappuccino Avelã", "15.90", "18.90", "21.90"),
                produtoComId(6, "Moccha Café", "14.90", "17.90", "20.90")));

        List<ProdutoResponse> products = produtoService.listarProdutos();

        assertThat(products).containsExactly(
                new ProdutoResponse(1, "Frappuccino Avelã", 15.9, 18.9, 21.9),
                new ProdutoResponse(6, "Moccha Café", 14.9, 17.9, 20.9));
    }

    @Test
    void listarProdutos_semProdutos_retornaListaVazia() {
        when(produtoDAO.findAll(BY_ID)).thenReturn(List.of());

        assertThat(produtoService.listarProdutos()).isEmpty();
    }

    private static Produto produtoComId(int id, String name, String small, String medium, String large) {
        Produto produto = new Produto(name, new BigDecimal(small), new BigDecimal(medium), new BigDecimal(large));
        ReflectionTestUtils.setField(produto, "id", id);
        return produto;
    }
}
