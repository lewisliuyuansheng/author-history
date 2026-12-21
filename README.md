# Author History Service

A Spring Boot REST service that builds an author's "history" from the HackerRank
jsonmock API. The history contains the author's `about` text followed by the title of
every article they wrote, collected across all pages of results.

## Requirements

- Java 21
- Maven 3.9+

## Build, test and run

```bash
mvn test              # run unit tests
mvn spring-boot:run   # start the app on http://localhost:8080
```

Or build a runnable jar:

```bash
mvn package
java -jar target/author-history-0.0.1-SNAPSHOT.jar
```

## API

### `GET /api/authors/history?author={name}`

| Parameter | Required | Description                         |
|-----------|----------|-------------------------------------|
| `author`  | yes      | Username of the author, e.g. `epaga` |

**Example**

```bash
curl "http://localhost:8080/api/authors/history?author=saintamh"
```

```json
{
  "author": "saintamh",
  "count": 2,
  "history": [
    "Google Is Eating Our Mail",
    "Why I’m Suing the US Government"
  ]
}
```

**Responses**

| Status | When                                                        |
|--------|-------------------------------------------------------------|
| 200    | History returned (may be an empty list for unknown authors) |
| 400    | `author` is missing or blank                                |
| 502    | The upstream jsonmock API failed or returned no body         |

Error bodies use the RFC 7807 `ProblemDetail` format.

## How the history is built

Implemented in `AuthorHistoryService.getAuthorHistory(String author)`:

1. Start with an empty `history` list.
2. Call `GET https://jsonmock.hackerrank.com/api/article_users?username={author}`.
3. Add the user's `about` field to the list, unless it is null or empty.
4. Call `GET https://jsonmock.hackerrank.com/api/articles?author={author}&page={n}`.
5. For each article in `data`:
   - add `title` if it is not null or empty;
   - otherwise add `story_title` if it is not null or empty;
   - otherwise skip the article.
6. Repeat steps 4–5 for every page up to `total_pages`.
7. Return the list.

Every upstream response has this envelope:

| Field         | Meaning                                         |
|---------------|-------------------------------------------------|
| `page`        | Current page                                    |
| `per_page`    | Maximum results per page                        |
| `total`       | Total number of matching records                |
| `total_pages` | Number of pages to fetch to get all the results |
| `data`        | Records on this page                            |

## Project layout

```
src/main/java/com/example/authorhistory
├── AuthorHistoryApplication.java      Spring Boot entry point
├── client/JsonMockClient.java         HTTP calls to the jsonmock API (RestClient)
├── controller/AuthorHistoryController.java   REST endpoint and error mapping
├── model/                             Response records (PagedResponse, Article, ArticleUser, AuthorHistoryResponse)
└── service/AuthorHistoryService.java  History-building and pagination logic
```

## Configuration

`src/main/resources/application.properties`:

| Property           | Default                               |
|--------------------|---------------------------------------|
| `server.port`      | `8080`                                |
| `jsonmock.base-url`| `https://jsonmock.hackerrank.com/api` |

Override any of them on the command line, e.g.
`java -jar target/author-history-0.0.1-SNAPSHOT.jar --server.port=9090`.

## Tests

- `AuthorHistoryServiceTest` uses `MockRestServiceServer` to stub the upstream API
  (no network needed) and covers results across multiple pages, the `story_title`
  fallback, skipping empty/null values, and authors with no articles.
- `AuthorHistoryControllerTest` uses `@WebMvcTest` to check the 200, 400 and 502 responses.
