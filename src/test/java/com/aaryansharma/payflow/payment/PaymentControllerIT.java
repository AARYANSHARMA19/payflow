package com.aaryansharma.payflow.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end test of the payment flow through the real Spring context:
 * JWT issuance, security filter, fraud scoring, persistence (H2), and response.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    private String obtainToken() throws Exception {
        String body = mockMvc.perform(post("/api/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pw\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    @Test
    void rejectsUnauthenticatedRequest() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"c1\",\"amount\":10.00,\"currency\":\"EUR\",\"country\":\"HU\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        String token = obtainToken();
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"\",\"amount\":-5,\"currency\":\"EURO\",\"country\":\"HUN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void processesAuthenticatedLowRiskPayment() throws Exception {
        String token = obtainToken();
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"c1\",\"amount\":10.00,\"currency\":\"EUR\",\"country\":\"HU\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("APPROVE")))
                .andExpect(jsonPath("$.customerId", is("c1")));
    }

    @Test
    void declinesBlockedCountryPayment() throws Exception {
        String token = obtainToken();
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"c2\",\"amount\":10.00,\"currency\":\"EUR\",\"country\":\"XX\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("DECLINE")));
    }
}
