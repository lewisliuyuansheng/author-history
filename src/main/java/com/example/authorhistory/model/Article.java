package com.example.authorhistory.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A record from /api/articles. Only the fields this service uses are mapped.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Article(
        String title,
        @JsonProperty("story_title") String storyTitle,
        String author) {
}
