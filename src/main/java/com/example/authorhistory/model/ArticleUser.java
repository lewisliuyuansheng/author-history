package com.example.authorhistory.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A record from /api/article_users. Only the fields this service uses are mapped.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ArticleUser(String username, String about) {
}
