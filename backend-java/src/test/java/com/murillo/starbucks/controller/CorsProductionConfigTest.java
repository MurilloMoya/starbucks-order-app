package com.murillo.starbucks.controller;

import com.murillo.starbucks.service.PedidoService;
import com.murillo.starbucks.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Simula a configuração de produção (variável CORS_ALLOWED_ORIGINS preenchida no Render):
 * só o domínio da Netlify pode chamar a API pelo navegador.
 */
@WebMvcTest(controllers = {ProdutoController.class, PedidoController.class})
@TestPropertySource(properties = "app.cors.allowed-origins=https://coffee-clone-murillo.netlify.app")
class CorsProductionConfigTest {

    private static final String ORIGEM_NETLIFY = "https://coffee-clone-murillo.netlify.app";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    void preflightCors_liberaFrontDaNetlify() throws Exception {
        mockMvc.perform(options("/orders")
                        .header("Origin", ORIGEM_NETLIFY)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ORIGEM_NETLIFY));
    }

    @Test
    void preflightCors_bloqueiaLocalhostEmProducao() throws Exception {
        mockMvc.perform(options("/orders")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
