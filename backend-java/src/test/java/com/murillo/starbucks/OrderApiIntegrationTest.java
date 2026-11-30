package com.murillo.starbucks;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.murillo.starbucks.entity.Order;
import com.murillo.starbucks.entity.Product;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.repository.OrderRepository;
import com.murillo.starbucks.repository.ProductRepository;
import com.murillo.starbucks.service.OrderService;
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
 * Teste de integração: sobe a aplicação inteira (controller -> service -> repository -> banco)
 * contra um PostgreSQL de verdade, criado no Docker pelo Testcontainers e apagado no final.
 *
 * Também prova que o mapeamento das entities passa no ddl-auto=validate.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OrderApiIntegrationTest {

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
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderService orderService;

    @Test
    void getProducts_returnsProductsFromDatabase() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].name").value("Frappuccino Avelã"))
                .andExpect(jsonPath("$[0].price_small").value(15.9));
    }

    @Test
    void createAndDeleteOrder_fullFlowAgainstRealDatabase() throws Exception {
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
        int orderId = created.get("id").asInt();
        // created_at veio do "default now()" do banco, não do Java
        assertThat(created.get("created_at").isNull()).isFalse();
        assertThat(orderRepository.existsById(orderId)).isTrue();

        // 2. exclui o pedido
        mockMvc.perform(delete("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detail").value("Pedido removido com sucesso"));
        assertThat(orderRepository.existsById(orderId)).isFalse();

        // 3. excluir de novo -> 404
        mockMvc.perform(delete("/orders/{id}", orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pedido não encontrado"));
    }

    /*
     * Simula um duplo clique na lixeira: duas exclusões do mesmo pedido ao mesmo tempo.
     * Uma deve remover e a outra deve receber "não encontrado" (404), nunca um erro 500.
     * Repete várias vezes porque condição de corrida nem sempre aparece na primeira tentativa.
     */
    @Test
    void deleteOrder_twoConcurrentDeletes_oneSucceedsAndTheOtherIsNotFound() throws Exception {
        Product product = productRepository.findById(1).orElseThrow();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (int attempt = 0; attempt < 20; attempt++) {
                Integer orderId = orderRepository.save(new Order("Concorrencia", product, "Grande", 1)).getId();
                CountDownLatch startTogether = new CountDownLatch(1);

                Callable<String> deleteTask = () -> {
                    startTogether.await();
                    try {
                        orderService.deleteOrder(orderId);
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
                assertThat(orderRepository.existsById(orderId)).isFalse();
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void createOrder_withUnknownProduct_returns404AndSavesNothing() throws Exception {
        long ordersBefore = orderRepository.count();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 999, "size": "Grande"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produto não encontrado"));

        assertThat(orderRepository.count()).isEqualTo(ordersBefore);
    }
}
