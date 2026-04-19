package com.gstarnet.karatprep.spring;

import com.gstarnet.karatprep.KaratInterviewPrepApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = KaratInterviewPrepApplication.class)
@AutoConfigureMockMvc
class OpenApiDocumentationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void documentsAllControllerPathsWithProblemAndSolutionDescriptions() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths['/payments/authorize'].post.summary")
                        .value("POST /payments/authorize - authorize a retry-safe payment"))
                .andExpect(jsonPath("$.paths['/payments/batches/validate'].post.summary")
                        .value("POST /payments/batches/validate - validate a payment batch before processing"))
                .andExpect(jsonPath("$.paths['/orders/{orderId}'].get.summary")
                        .value("GET /orders/{orderId} - look up an order"))
                .andExpect(jsonPath("$.paths['/ready'].get.summary")
                        .value("GET /ready - lightweight readiness signal"))
                .andExpect(content().string(containsString("Problem:")))
                .andExpect(content().string(containsString("Implemented solution:")))
                .andExpect(content().string(containsString("Request URL: POST /payments/authorize")));
    }
}
