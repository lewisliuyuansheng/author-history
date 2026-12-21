package com.example.authorhistory.controller;

import com.example.authorhistory.model.AuthorHistoryResponse;
import com.example.authorhistory.service.AuthorHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

@RestController
@RequestMapping("/api/authors")
public class AuthorHistoryController {

    private final AuthorHistoryService service;

    public AuthorHistoryController(AuthorHistoryService service) {
        this.service = service;
    }

    /**
     * GET /api/authors/history?author=epaga
     */
    @GetMapping("/history")
    public AuthorHistoryResponse getAuthorHistory(@RequestParam String author) {
        if (author.isBlank()) {
            throw new IllegalArgumentException("author must not be blank");
        }
        return AuthorHistoryResponse.of(author, service.getAuthorHistory(author.trim()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleBadRequest(IllegalArgumentException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(RestClientException.class)
    ProblemDetail handleUpstreamFailure(RestClientException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "Failed to fetch data from upstream API: " + ex.getMessage());
    }
}
