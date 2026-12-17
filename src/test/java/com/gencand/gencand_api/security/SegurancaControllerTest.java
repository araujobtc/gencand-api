package com.gencand.gencand_api.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SegurancaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void endpointProtegidoSemTokenRetornaUnauthorized() throws Exception {
        mockMvc.perform(get("/api/curriculos"))
            .andExpect(status().isUnauthorized());
    }
}
