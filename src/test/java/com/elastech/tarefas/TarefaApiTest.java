package com.elastech.tarefas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sobe a aplicação inteira com um banco em memória só pro teste (não mexe no arquivo ./data).
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:teste")
@AutoConfigureMockMvc
class TarefaApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void cadastraEListaTarefas() throws Exception {
        mvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\": \"Estudar JPA\", \"feita\": true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Estudar JPA"))
                .andExpect(jsonPath("$.feita").value(true));

        mvc.perform(get("/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Estudar JPA"));
    }
}
