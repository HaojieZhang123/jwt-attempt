package com.example.jwt_attempt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.jwt_attempt.model.payload.request.LoginRequest;
import com.example.jwt_attempt.model.payload.request.RegisterRequest;
import com.example.jwt_attempt.model.payload.response.AuthResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.sql.init.mode=always",
        "haojie.jwtdemo.jwtSecret=test_secret_key_for_tests_which_is_long_enough_123456",
        "haojie.jwtdemo.jwtExpirationMs=60000",
        "haojie.jwtdemo.refreshExpirationDays=7"
})
@AutoConfigureMockMvc
public class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void registerAndLoginFlow() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setEmail("inttest@mail.com");
        register.setUsername("inttest");
        register.setPassword("testpass123");

        MvcResult reg = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();

        // now login
        LoginRequest login = new LoginRequest();
        login.setUsername("inttest");
        login.setPassword("testpass123");

        MvcResult res = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        String json = res.getResponse().getContentAsString();
        AuthResponse auth = objectMapper.readValue(json, AuthResponse.class);

        assertThat(auth.getJwtToken()).isNotBlank();
        assertThat(auth.getRefreshToken()).isNotBlank();
    }
}
