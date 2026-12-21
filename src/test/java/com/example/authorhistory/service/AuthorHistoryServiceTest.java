package com.example.authorhistory.service;

import com.example.authorhistory.client.JsonMockClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;

class AuthorHistoryServiceTest {

    private static final String BASE = "http://mock/api";

    private MockRestServiceServer server;
    private AuthorHistoryService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new AuthorHistoryService(new JsonMockClient(builder, BASE));
    }

    @Test
    void collectsAboutAndTitlesAcrossAllPages() {
        expect("/article_users?username=epaga&page=1", """
                {"page":1,"per_page":10,"total":1,"total_pages":1,
                 "data":[{"username":"epaga","about":"Java dev"}]}""");
        expect("/articles?author=epaga&page=1", """
                {"page":1,"per_page":2,"total":4,"total_pages":2,
                 "data":[{"title":"First","story_title":null},
                         {"title":null,"story_title":"Story fallback"}]}""");
        expect("/articles?author=epaga&page=2", """
                {"page":2,"per_page":2,"total":4,"total_pages":2,
                 "data":[{"title":"","story_title":""},
                         {"title":"Last","story_title":"ignored"}]}""");

        List<String> history = service.getAuthorHistory("epaga");

        assertThat(history).containsExactly("Java dev", "First", "Story fallback", "Last");
        server.verify();
    }

    @Test
    void skipsEmptyAboutAndHandlesNoArticles() {
        expect("/article_users?username=nobody&page=1", """
                {"page":1,"per_page":10,"total":1,"total_pages":1,
                 "data":[{"username":"nobody","about":""}]}""");
        expect("/articles?author=nobody&page=1", """
                {"page":1,"per_page":10,"total":0,"total_pages":0,"data":[]}""");

        assertThat(service.getAuthorHistory("nobody")).isEmpty();
        server.verify();
    }

    @Test
    void skipsNullAboutAndUnknownUser() {
        expect("/article_users?username=ghost&page=1", """
                {"page":1,"per_page":10,"total":0,"total_pages":0,"data":[]}""");
        expect("/articles?author=ghost&page=1", """
                {"page":1,"per_page":10,"total":1,"total_pages":1,
                 "data":[{"title":null,"story_title":null}]}""");

        assertThat(service.getAuthorHistory("ghost")).isEmpty();
        server.verify();
    }

    private void expect(String pathAndQuery, String json) {
        server.expect(requestTo(BASE + pathAndQuery))
                .andExpect(method(GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }
}
