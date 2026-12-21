package com.example.authorhistory.client;

import com.example.authorhistory.model.Article;
import com.example.authorhistory.model.ArticleUser;
import com.example.authorhistory.model.PagedResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Thin HTTP client for https://jsonmock.hackerrank.com/api.
 */
@Component
public class JsonMockClient {

    private static final ParameterizedTypeReference<PagedResponse<ArticleUser>> USERS_TYPE =
            new ParameterizedTypeReference<>() { };
    private static final ParameterizedTypeReference<PagedResponse<Article>> ARTICLES_TYPE =
            new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public JsonMockClient(RestClient.Builder builder,
                          @Value("${jsonmock.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    /** GET /article_users?username={username}&page={page} */
    public PagedResponse<ArticleUser> getArticleUsers(String username, int page) {
        return get("/article_users", "username", username, page, USERS_TYPE);
    }

    /** GET /articles?author={author}&page={page} */
    public PagedResponse<Article> getArticles(String author, int page) {
        return get("/articles", "author", author, page, ARTICLES_TYPE);
    }

    private <T> PagedResponse<T> get(String path, String paramName, String value, int page,
                                     ParameterizedTypeReference<PagedResponse<T>> type) {
        PagedResponse<T> body = restClient.get()
                .uri(uri -> uri.path(path)
                        .queryParam(paramName, value)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(type);
        if (body == null) {
            throw new RestClientException("Empty response from " + path + " (page " + page + ")");
        }
        return body;
    }
}
