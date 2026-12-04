package com.learning.springboot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UserCrudIntegrationTest {

    private static final String USERS_URL = "/api/v1/users";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void completesCrudFlowUsingRealRepository() throws Exception {
        mockMvc.perform(post(USERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("Ana", "ana@example.com")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", USERS_URL + "/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Ana"));

        mockMvc.perform(get(USERS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ana@example.com"));

        mockMvc.perform(get(USERS_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana"));

        mockMvc.perform(put(USERS_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("Ana María", "ana@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana María"))
                .andExpect(jsonPath("$.email").value("ana@example.com"));

        mockMvc.perform(delete(USERS_URL + "/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(USERS_URL + "/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void returnsConsistentBadRequestForNonNumericId() throws Exception {
        mockMvc.perform(get(USERS_URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Uno o más parámetros de la solicitud tienen un formato inválido"))
                .andExpect(jsonPath("$.path").value(USERS_URL + "/abc"))
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }

    private String userJson(String firstName, String email) {
        return "{\"firstName\":\"" + firstName + "\","
                + "\"lastName\":\"Pérez\","
                + "\"email\":\"" + email + "\","
                + "\"active\":true}";
    }
}
