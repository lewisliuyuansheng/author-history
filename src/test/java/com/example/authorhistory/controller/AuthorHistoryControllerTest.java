package com.example.authorhistory.controller;

import com.example.authorhistory.service.AuthorHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClientException;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthorHistoryController.class)
class AuthorHistoryControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuthorHistoryService service;

    @Test
    void returnsHistory() throws Exception {
        when(service.getAuthorHistory("epaga")).thenReturn(List.of("about", "title"));

        mvc.perform(get("/api/authors/history").param("author", "epaga"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("epaga"))
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.history[1]").value("title"));
    }

    @Test
    void rejectsMissingOrBlankAuthor() throws Exception {
        mvc.perform(get("/api/authors/history")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/authors/history").param("author", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void mapsUpstreamFailureTo502() throws Exception {
        when(service.getAuthorHistory("x")).thenThrow(new RestClientException("boom"));

        mvc.perform(get("/api/authors/history").param("author", "x"))
                .andExpect(status().isBadGateway());
    }
}
