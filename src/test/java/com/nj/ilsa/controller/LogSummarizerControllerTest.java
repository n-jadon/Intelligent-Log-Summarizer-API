package com.nj.ilsa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class LogSummarizerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testSummarizeLogsTextEndpoint() throws Exception {
        String testLog = "java.lang.NullPointerException at UserService.java:45";

        mockMvc.perform(post("/api/logs/summarize-text")
                .param("logContent", testLog)
                .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rootCause").exists())
                .andExpect(jsonPath("$.suggestedFix").exists())
                .andExpect(jsonPath("$.summary").exists());
    }
}

