package com.reaktiv.service;

import com.reaktiv.entity.Movie;
import com.reaktiv.exception.ResourceNotFoundException;
import com.reaktiv.payload.mappers.MovieMapper;
import com.reaktiv.payload.messages.ErrorMessages;
import com.reaktiv.payload.request.MovieRequest;
import com.reaktiv.payload.response.MovieResponse;
import com.reaktiv.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Spy
    private MovieMapper movieMapper; // gerçek mapper inject edilecek

    @InjectMocks
    private MovieService movieService;

    // -------------------
    // FIND BY ID
    // -------------------
    @Test
    void testFindById_Success() {
        Movie movie = Movie.builder().id(1L).title("Inception").slug("inception").build();
        when(movieRepository.findById(1L)).thenReturn(Mono.just(movie));

        Mono<MovieResponse> result = movieService.findById(1L);

        StepVerifier.create(result)
                .expectNextMatches(r -> r.getTitle().equals("Inception") && r.getSlug().equals("inception"))
                .verifyComplete();
    }

    @Test
    void testFindById_NotFound() {
        when(movieRepository.findById(1L)).thenReturn(Mono.empty());

        Mono<MovieResponse> result = movieService.findById(1L);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof ResourceNotFoundException &&
                        e.getMessage().equals(ErrorMessages.MOVIE_NOT_FOUND + "1"))
                .verify();
    }

    // -------------------
    // DELETE BY ID
    // -------------------
    @Test
    void testDeleteById_Success() {
        Movie movie = Movie.builder().id(1L).title("Inception").slug("inception").build();
        when(movieRepository.findById(1L)).thenReturn(Mono.just(movie));
        when(movieRepository.delete(movie)).thenReturn(Mono.empty());

        Mono<MovieResponse> result = movieService.deleteById(1L);

        StepVerifier.create(result)
                .expectNextMatches(r -> r.getTitle().equals("Inception") && r.getSlug().equals("inception"))
                .verifyComplete();

        verify(movieRepository, times(1)).delete(movie);
    }

    @Test
    void testDeleteById_NotFound() {
        when(movieRepository.findById(1L)).thenReturn(Mono.empty());

        Mono<MovieResponse> result = movieService.deleteById(1L);

        StepVerifier.create(result)
                .expectErrorMatches(e -> e instanceof RuntimeException &&
                        e.getMessage().equals(ErrorMessages.MOVIE_NOT_FOUND + "1"))
                .verify();
    }

    // -------------------
    // SAVE
    // -------------------
    @Test
    void testSave_Success() {
        MovieRequest request = MovieRequest.builder().title("Inception").slug("inception").build();
        Movie savedMovie = Movie.builder().id(1L).title("Inception").slug("inception").build();

        when(movieRepository.save(any(Movie.class))).thenReturn(Mono.just(savedMovie));

        Mono<MovieResponse> result = movieService.save(request);

        StepVerifier.create(result)
                .expectNextMatches(r -> r.getTitle().equals("Inception") && r.getSlug().equals("inception"))
                .verifyComplete();
    }

    // -------------------
    // SAVE ALL
    // -------------------
    @Test
    void testSaveAll_Success() {
        MovieRequest req1 = MovieRequest.builder().title("Inception").slug("inception").build();
        MovieRequest req2 = MovieRequest.builder().title("Interstellar").slug("interstellar").build();

        Movie saved1 = Movie.builder().id(1L).title("Inception").slug("inception").build();
        Movie saved2 = Movie.builder().id(2L).title("Interstellar").slug("interstellar").build();

        // burada artık herhangi bir Movie nesnesi geldiğinde dönüş sağlayacak
        when(movieRepository.save(any(Movie.class)))
                .thenReturn(Mono.just(saved1))
                .thenReturn(Mono.just(saved2)); // sırayla dönsün

        Flux<MovieRequest> requests = Flux.just(req1, req2);
        Flux<MovieResponse> result = movieService.saveAll(requests);

        StepVerifier.create(result)
                .expectNextMatches(r -> r.getTitle().equals("Inception"))
                .expectNextMatches(r -> r.getTitle().equals("Interstellar"))
                .verifyComplete();
    }


    // -------------------
    // GET MOVIES BY PAGE
    // -------------------
    @Test
    void testGetMoviesByPage() {
        Movie m1 = Movie.builder().id(1L).title("Inception").slug("inception").build();
        Movie m2 = Movie.builder().id(2L).title("Interstellar").slug("interstellar").build();
        Movie m3 = Movie.builder().id(3L).title("Tenet").slug("tenet").build();

        when(movieRepository.findAll()).thenReturn(Flux.just(m1, m2, m3));

        Flux<MovieResponse> result = movieService.getMoviesByPage(0, 2); // page 0, size 2

        StepVerifier.create(result)
                .expectNextMatches(r -> r.getTitle().equals("Inception"))
                .expectNextMatches(r -> r.getTitle().equals("Interstellar"))
                .verifyComplete();
    }

}

