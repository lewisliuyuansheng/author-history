package com.example.authorhistory.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Envelope returned by every jsonmock endpoint.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PagedResponse<T>(
        int page,
        @JsonProperty("per_page") int perPage,
        int total,
        @JsonProperty("total_pages") int totalPages,
        List<T> data) {

    public List<T> safeData() {
        return data == null ? List.of() : data;
    }
}
