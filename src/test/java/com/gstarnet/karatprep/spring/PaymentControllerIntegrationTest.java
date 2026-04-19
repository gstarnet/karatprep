package com.gstarnet.karatprep.spring;

import com.gstarnet.karatprep.KaratInterviewPrepApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = KaratInterviewPrepApplication.class)
@AutoConfigureMockMvc
class PaymentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void authorizesPaymentThroughHttp() throws Exception {
        mockMvc.perform(post("/payments/authorize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idempotencyKey": "http-idem-1",
                                  "orderId": "order-100",
                                  "customerId": "customer-1",
                                  "amount": "42.50",
                                  "currency": "USD"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AUTHORIZED")))
                .andExpect(jsonPath("$.replayed", is(false)));
    }

    @Test
    void validatesBadPaymentRequestThroughHttp() throws Exception {
        mockMvc.perform(post("/payments/authorize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idempotencyKey": "",
                                  "orderId": "order-100",
                                  "customerId": "customer-1",
                                  "amount": "0",
                                  "currency": "USD"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Request validation failed")));
    }

    @Test
    void looksUpOrderThroughHttp() throws Exception {
        mockMvc.perform(get("/orders/order-100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("order-100")))
                .andExpect(jsonPath("$.status", is("OPEN")));
    }
}
