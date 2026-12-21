package com.example.authorhistory.service;

import com.example.authorhistory.client.JsonMockClient;
import com.example.authorhistory.model.Article;
import com.example.authorhistory.model.ArticleUser;
import com.example.authorhistory.model.PagedResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthorHistoryService {

    private final JsonMockClient client;

    public AuthorHistoryService(JsonMockClient client) {
        this.client = client;
    }

    /**
     * Builds the author's history: their non-empty "about" text first, followed by the title
     * (or story_title as a fallback) of every article they wrote, across all pages.
     */
    public List<String> getAuthorHistory(String author) {
        // 1. Initialize the history array.
        List<String> history = new ArrayList<>();

        // 2-3. Query article_users and store the "about" field when it is present.
        PagedResponse<ArticleUser> users = client.getArticleUsers(author, 1);
        for (ArticleUser user : users.safeData()) {
            if (hasText(user.about())) {
                history.add(user.about());
            }
        }

        // 4-6. Query articles page by page, based on total_pages.
        int page = 1;
        int totalPages;
        do {
            PagedResponse<Article> articles = client.getArticles(author, page);
            for (Article article : articles.safeData()) {
                // 5. title, else story_title, else skip.
                if (hasText(article.title())) {
                    history.add(article.title());
                } else if (hasText(article.storyTitle())) {
                    history.add(article.storyTitle());
                }
            }
            totalPages = articles.totalPages();
            page++;
        } while (page <= totalPages);

        // 7. Return the history array.
        return history;
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
