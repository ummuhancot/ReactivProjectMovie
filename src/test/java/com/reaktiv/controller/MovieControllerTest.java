package com.reaktiv.controller;

import com.reaktiv.payload.request.MovieRequest;
import com.reaktiv.payload.response.MovieResponse;
import com.reaktiv.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private MovieService movieService;

    private MovieResponse movieResponse1;
    private MovieResponse movieResponse2;

    private MovieRequest movieRequest1;
    private MovieRequest movieRequest2;

    @BeforeEach
    void setUp() {
        movieResponse1 = MovieResponse.builder().title("Inception").slug("inception").build();
        movieResponse2 = MovieResponse.builder().title("Interstellar").slug("interstellar").build();

        movieRequest1 = MovieRequest.builder().title("Inception").slug("inception").build();
        movieRequest2 = MovieRequest.builder().title("Interstellar").slug("interstellar").build();
    }

    @Test
    void testGetById_Success() {
        Mockito.when(movieService.findById(1L)).thenReturn(Mono.just(movieResponse1));

        webTestClient.get()
                .uri("/movies/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(MovieResponse.class)
                .consumeWith(res -> {
                    MovieResponse body = res.getResponseBody();
                    assert body != null;
                    assert body.getTitle().equals("Inception");
                });
    }

    @Test
    void testGetById_NotFound() {
        Mockito.when(movieService.findById(1L)).thenReturn(Mono.error(new RuntimeException("Not found")));

        webTestClient.get()
                .uri("/movies/1")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testDelete_Success() {
        Mockito.when(movieService.deleteById(1L)).thenReturn(Mono.just(movieResponse1));

        webTestClient.delete()
                .uri("/movies/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(MovieResponse.class)
                .consumeWith(res -> {
                    MovieResponse body = res.getResponseBody();
                    assert body != null;
                    assert body.getTitle().equals("Inception");
                });
    }

    @Test
    void testDelete_NotFound() {
        Mockito.when(movieService.deleteById(1L)).thenReturn(Mono.error(new RuntimeException("Not found")));

        webTestClient.delete()
                .uri("/movies/1")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testSave_Success() {
        Mockito.when(movieService.save(movieRequest1)).thenReturn(Mono.just(movieResponse1));

        webTestClient.post()
                .uri("/movies")
                .bodyValue(movieRequest1)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MovieResponse.class)
                .consumeWith(res -> {
                    MovieResponse body = res.getResponseBody();
                    assert body != null;
                    assert body.getTitle().equals("Inception");
                });
    }

    @Test
    void testSaveAll_Success() {
        Flux<MovieRequest> requests = Flux.just(movieRequest1, movieRequest2);
        Flux<MovieResponse> responses = Flux.just(movieResponse1, movieResponse2);

        Mockito.when(movieService.saveAll(Mockito.any(Flux.class))).thenReturn(responses);

        webTestClient.post()
                .uri("/movies/bulk")
                .body(requests, MovieRequest.class)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(MovieResponse.class)
                .hasSize(2)
                .consumeWith(res -> {
                    assert res.getResponseBody() != null;
                    assert res.getResponseBody().get(0).getTitle().equals("Inception");
                    assert res.getResponseBody().get(1).getTitle().equals("Interstellar");
                });
    }

    @Test
    void testGetAll_Success() {
        Mockito.when(movieService.findAll()).thenReturn(Flux.just(movieResponse1, movieResponse2));

        webTestClient.get()
                .uri("/movies")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(MovieResponse.class)
                .hasSize(2);
    }

    @Test
    void testGetMoviesByPage_Success() {
        Mockito.when(movieService.getMoviesByPage(0, 2)).thenReturn(Flux.just(movieResponse1, movieResponse2));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/movies/page")
                        .queryParam("page", 0)
                        .queryParam("size", 2)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(MovieResponse.class)
                .hasSize(2);
    }

}
