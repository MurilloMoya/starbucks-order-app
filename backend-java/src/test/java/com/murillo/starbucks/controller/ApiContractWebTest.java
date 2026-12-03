package com.murillo.starbucks.controller;

import com.murillo.starbucks.dto.OrderCreateRequest;
import com.murillo.starbucks.dto.OrderResponse;
import com.murillo.starbucks.dto.ProductResponse;
import com.murillo.starbucks.exception.ResourceNotFoundException;
import com.murillo.starbucks.service.OrderService;
import com.murillo.starbucks.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa só a camada web (controllers + tratamento de erros + JSON), com os services mockados.
 * O objetivo é travar o contrato da API que o front-end usa: rotas, nomes de campos e status codes.
 */
@WebMvcTest(controllers = {ProductController.class, OrderController.class})
class ApiContractWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private OrderService orderService;

    @Test
    void getProducts_returnsListWithSnakeCaseFields() throws Exception {
        when(productService.listProducts()).thenReturn(List.of(
                new ProductResponse(1, "Frappuccino Avelã", 15.9, 18.9, 21.9)));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Frappuccino Avelã"))
                .andExpect(jsonPath("$[0].price_small").value(15.9))
                .andExpect(jsonPath("$[0].price_medium").value(18.9))
                .andExpect(jsonPath("$[0].price_large").value(21.9));
    }

    @Test
    void postOrder_withValidBody_returns200AndCreatedOrder() throws Exception {
        when(orderService.createOrder(any(OrderCreateRequest.class))).thenReturn(new OrderResponse(
                9, "Murillo", 2, "Médio", 2, LocalDateTime.of(2026, 11, 28, 18, 22, 57, 259_901_000)));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 2, "size": "Médio", "quantity": 2}
                                """))
                .andExpect(status().isOk()) // o contrato define 200 (não 201)
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.customer_name").value("Murillo"))
                .andExpect(jsonPath("$.product_id").value(2))
                .andExpect(jsonPath("$.size").value("Médio"))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.created_at").value("2026-11-28T18:22:57.259901"));
    }

    /*
     * O contrato da API usa sempre 6 dígitos de microssegundos (".610000") e omite a fração
     * quando ela é zero. Estes casos garantem esse formato.
     */
    @ParameterizedTest
    @CsvSource({
            "610000000, 2026-11-28T18:22:57.610000",
            "0,         2026-11-28T18:22:57"
    })
    void postOrder_createdAtUsesSixDigitMicroseconds(int nanos, String expected) throws Exception {
        when(orderService.createOrder(any(OrderCreateRequest.class))).thenReturn(new OrderResponse(
                9, "Murillo", 2, "Grande", 1, LocalDateTime.of(2026, 11, 28, 18, 22, 57, nanos)));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 2, "size": "Grande"}
                                """))
                .andExpect(jsonPath("$.created_at").value(expected));
    }

    @Test
    void postOrder_withoutQuantity_usesDefaultOne() throws Exception {
        when(orderService.createOrder(any(OrderCreateRequest.class))).thenReturn(new OrderResponse(
                1, "Murillo", 1, "Grande", 1, LocalDateTime.of(2026, 11, 28, 10, 0)));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 1, "size": "Grande"}
                                """))
                .andExpect(status().isOk());

        verify(orderService).createOrder(new OrderCreateRequest("Murillo", 1, "Grande", 1));
    }

    @Test
    void postOrder_withInvalidFields_returns422WithEveryFieldError() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "", "product_id": 1, "size": "Gigante", "quantity": 0}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", hasSize(3)))
                .andExpect(jsonPath("$.detail[0].field").value("customer_name"))
                .andExpect(jsonPath("$.detail[0].message").value("O nome do cliente é obrigatório"))
                .andExpect(jsonPath("$.detail[1].field").value("quantity"))
                .andExpect(jsonPath("$.detail[1].message").value("A quantidade deve ser pelo menos 1"))
                .andExpect(jsonPath("$.detail[2].field").value("size"))
                .andExpect(jsonPath("$.detail[2].message").value("O tamanho deve ser Pequeno, Médio ou Grande"));

        verify(orderService, never()).createOrder(any());
    }

    @Test
    void postOrder_withNameLongerThan50_returns422() throws Exception {
        String longName = "A".repeat(51);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "%s", "product_id": 1, "size": "Pequeno"}
                                """.formatted(longName)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].field").value("customer_name"))
                .andExpect(jsonPath("$.detail[0].message").value("O nome do cliente deve ter no máximo 50 caracteres"));
    }

    @Test
    void postOrder_withWrongType_returns422() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": "abc", "size": "Grande"}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].field").value("product_id"));
    }

    /* Números com casas decimais em campos inteiros devem ser recusados, não truncados (2.7 -> 2). */
    @ParameterizedTest
    @CsvSource({
            "'{\"customer_name\": \"Murillo\", \"product_id\": 1, \"size\": \"Grande\", \"quantity\": 2.7}', quantity",
            "'{\"customer_name\": \"Murillo\", \"product_id\": 1.9, \"size\": \"Grande\"}',                   product_id"
    })
    void postOrder_withDecimalInIntegerField_returns422(String body, String field) throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].field").value(field));

        verify(orderService, never()).createOrder(any());
    }

    @Test
    void postOrder_withIntegerOutOfRange_returns422PointingToTheField() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 1, "size": "Grande", "quantity": 99999999999}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].field").value("quantity"))
                .andExpect(jsonPath("$.detail[0].message").value("Valor inválido para este campo"));
    }

    @Test
    void postOrder_withMalformedJson_returns422() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{nao e json"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].field").value("body"));
    }

    @Test
    void postOrder_withUnknownProduct_returns404() throws Exception {
        when(orderService.createOrder(any(OrderCreateRequest.class)))
                .thenThrow(new ResourceNotFoundException("Produto não encontrado"));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 999, "size": "Grande"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produto não encontrado"));
    }

    @Test
    void deleteOrder_existing_returns200WithMessage() throws Exception {
        mockMvc.perform(delete("/orders/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detail").value("Pedido removido com sucesso"));

        verify(orderService).deleteOrder(5);
    }

    @Test
    void deleteOrder_unknown_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Pedido não encontrado")).when(orderService).deleteOrder(5);

        mockMvc.perform(delete("/orders/5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pedido não encontrado"));
    }

    @Test
    void deleteOrder_withNonNumericId_returns422() throws Exception {
        mockMvc.perform(delete("/orders/abc"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail[0].field").value("order_id"))
                .andExpect(jsonPath("$.detail[0].message").value("Deve ser um número inteiro"));
    }

    @Test
    void unknownRoute_returns404WithDetail() throws Exception {
        mockMvc.perform(get("/rota-que-nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Not Found"));
    }

    @Test
    void unsupportedHttpMethod_returns405WithAllowHeader() throws Exception {
        mockMvc.perform(put("/orders"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.detail").value("Method Not Allowed"));
    }

    @Test
    void postOrder_withUnsupportedContentType_returns415NotServerError() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("""
                                {"customer_name": "Murillo", "product_id": 1, "size": "Grande"}
                                """))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.detail").value("Unsupported Media Type"));

        verify(orderService, never()).createOrder(any());
    }

    // Sem a variável CORS_ALLOWED_ORIGINS, só o front rodando na própria máquina é liberado.
    @ParameterizedTest
    @CsvSource({"http://127.0.0.1:5501", "http://localhost:5500"})
    void corsPreflight_allowsLocalFrontByDefault(String localOrigin) throws Exception {
        mockMvc.perform(options("/orders")
                        .header("Origin", localOrigin)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", localOrigin));
    }

    @Test
    void corsPreflight_blocksUnknownOrigin() throws Exception {
        mockMvc.perform(options("/orders")
                        .header("Origin", "https://site-desconhecido.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
