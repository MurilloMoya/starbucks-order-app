package com.murillo.starbucks;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.murillo.starbucks.dao.PedidoDAO;
import com.murillo.starbucks.dao.ProdutoDAO;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.model.Pedido;
import com.murillo.starbucks.model.Produto;
import com.murillo.starbucks.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração: sobe a aplicação inteira (controller -> service -> DAO -> banco)
 * contra um PostgreSQL de verdade, criado no Docker pelo Testcontainers e apagado no final.
 *
 * Também prova que o mapeamento das entidades passa no ddl-auto=validate.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PedidoApiIntegrationTest {

    // @ServiceConnection faz o Spring usar este container no lugar do banco do .env
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
            .withInitScript("db/schema.sql");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PedidoDAO pedidoDAO;

    @Autowired
    private ProdutoDAO produtoDAO;

    @Autowired
    private PedidoService pedidoService;

    @Test
    void getProdutos_retornaProdutosDoBanco() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].name").value("Frappuccino Avelã"))
                .andExpect(jsonPath("$[0].price_small").value(15.9));
    }

    @Test
    void criarEExcluirPedido_fluxoCompletoNoBancoReal() throws Exception {
        // 1. cria o pedido
        String body = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 2, "size": "Médio", "quantity": 2}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer_name").value("Murillo"))
                .andExpect(jsonPath("$.product_id").value(2))
                .andExpect(jsonPath("$.size").value("Médio"))
                .andExpect(jsonPath("$.quantity").value(2))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode created = objectMapper.readTree(body);
        int pedidoId = created.get("id").asInt();
        // created_at veio do "default now()" do banco, não do Java
        assertThat(created.get("created_at").isNull()).isFalse();
        assertThat(pedidoDAO.existsById(pedidoId)).isTrue();

        // 2. exclui o pedido
        mockMvc.perform(delete("/orders/{id}", pedidoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detail").value("Pedido removido com sucesso"));
        assertThat(pedidoDAO.existsById(pedidoId)).isFalse();

        // 3. excluir de novo -> 404
        mockMvc.perform(delete("/orders/{id}", pedidoId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pedido não encontrado"));
    }

    /*
     * Simula um duplo clique na lixeira: duas exclusões do mesmo pedido ao mesmo tempo.
     * Uma deve remover e a outra deve receber "não encontrado" (404), nunca um erro 500.
     * Repete várias vezes porque condição de corrida nem sempre aparece na primeira tentativa.
     */
    @Test
    void excluirPedido_duasExclusoesSimultaneas_umaFuncionaEAOutraRetornaNaoEncontrado() throws Exception {
        Produto produto = produtoDAO.findById(1).orElseThrow();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (int attempt = 0; attempt < 20; attempt++) {
                Integer pedidoId = pedidoDAO.save(new Pedido("Concorrencia", produto, "Grande", 1)).getId();
                CountDownLatch startTogether = new CountDownLatch(1);

                Callable<String> deleteTask = () -> {
                    startTogether.await();
                    try {
                        pedidoService.excluirPedido(pedidoId);
                        return "removido";
                    } catch (ResourceNotFoundException notFound) {
                        return "não encontrado";
                    }
                };
                Future<String> first = executor.submit(deleteTask);
                Future<String> second = executor.submit(deleteTask);
                startTogether.countDown();

                assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                        .containsExactlyInAnyOrder("removido", "não encontrado");
                assertThat(pedidoDAO.existsById(pedidoId)).isFalse();
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void criarPedido_comProdutoInexistente_retorna404ENaoSalvaNada() throws Exception {
        long ordersBefore = pedidoDAO.count();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 999, "size": "Grande"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produto não encontrado"));

        assertThat(pedidoDAO.count()).isEqualTo(ordersBefore);
    }
}
