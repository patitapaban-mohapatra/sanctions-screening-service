package com.azentio.screening;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ScreeningIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Test
    void exactSanctionsMatchAndAudit() throws Exception {
        mvc.perform(post("/api/v1/screen").contentType(MediaType.APPLICATION_JSON).content("{\"counterpartyName\":\"Ivan Petrov Sokolov\",\"paymentId\":\"P-1\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.decision").value("BLOCK")).andExpect(jsonPath("$.score").value(1.0)).andExpect(jsonPath("$.matchedEntryId").value("S001"));
        mvc.perform(get("/api/v1/audit").param("paymentId", "P-1")).andExpect(status().isOk()).andExpect(jsonPath("$[0].rawName").value("Ivan Petrov Sokolov"));
    }

    @Test
    void stripsLegalSuffixAndPunctuation() throws Exception {
        mvc.perform(post("/api/v1/screen").contentType(MediaType.APPLICATION_JSON).content("{\"counterpartyName\":\"Acme Trading Holdings Ltd.\",\"paymentId\":\"P-2\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.decision").value("BLOCK")).andExpect(jsonPath("$.matchedEntryId").value("S003"));
    }

    @Test
    void reviewBandReturnsCorrectEntry() throws Exception {
        mvc.perform(post("/api/v1/screen").contentType(MediaType.APPLICATION_JSON).content("{\"counterpartyName\":\"LI WE\",\"paymentId\":\"P-3\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.decision").value("REVIEW")).andExpect(jsonPath("$.matchedEntryId").value("S008"));
    }

    @Test
    void unrelatedNameIsClear() throws Exception {
        mvc.perform(post("/api/v1/screen").contentType(MediaType.APPLICATION_JSON).content("{\"counterpartyName\":\"Zephyr Nine Consulting\",\"paymentId\":\"P-4\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.decision").value("CLEAR")).andExpect(jsonPath("$.matchedEntryId").doesNotExist());
    }

    @Test
    void blankNameIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/screen").contentType(MediaType.APPLICATION_JSON).content("{\"counterpartyName\":\" \",\"paymentId\":\"P-5\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
    }

    @Test
    void batchPreservesOrderAndCounts() throws Exception {
        String body = "[{\"counterpartyName\":\"Ivan Petrov Sokolov\",\"paymentId\":\"B1\"},{\"counterpartyName\":\"LI WE\",\"paymentId\":\"B2\"},{\"counterpartyName\":\"Zephyr Nine Consulting\",\"paymentId\":\"B3\"}]";
        mvc.perform(post("/api/v1/screen/batch").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.blocked").value(1)).andExpect(jsonPath("$.review").value(1)).andExpect(jsonPath("$.clear").value(1)).andExpect(jsonPath("$.results[0].paymentId").value("B1")).andExpect(jsonPath("$.results[1].paymentId").value("B2"));
    }

    @Test
    void invalidBatchWritesNoAudit() throws Exception {
        String body = "[{\"counterpartyName\":\"Ivan Petrov Sokolov\",\"paymentId\":\"ATOMIC-1\"},{\"counterpartyName\":\" \",\"paymentId\":\"ATOMIC-2\"}]";
        mvc.perform(post("/api/v1/screen/batch").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/audit").param("paymentId", "ATOMIC-1")).andExpect(status().isOk()).andExpect(jsonPath("$[0]").doesNotExist());
    }

    @Test
    void listTypeFilterExcludesSanctions() throws Exception {
        mvc.perform(post("/api/v1/screen").contentType(MediaType.APPLICATION_JSON).content("{\"counterpartyName\":\"Ivan Petrov Sokolov\",\"paymentId\":\"FILTER-1\",\"listTypes\":[\"PEP\"]}")).andExpect(status().isOk()).andExpect(jsonPath("$.decision").value("CLEAR"));
    }
}
