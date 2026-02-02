package com.reaktiv.controller;

import com.reaktiv.entity.Movie;
import com.reaktiv.payload.request.MovieRequest;
import com.reaktiv.payload.response.MovieResponse;
import com.reaktiv.repository.MovieRepository;
import com.reaktiv.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    // Tek kayıt
    @PostMapping
    public Mono<ResponseEntity<MovieResponse>> save(@RequestBody MovieRequest movie) {
        return movieService.save(movie)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved));
    }

    // Çoklu kayıt
    @PostMapping("/bulk")
    public Flux<MovieResponse> saveAll(@RequestBody Flux<MovieRequest> movies) {
        return movieService.saveAll(movies)
                .map(savedMovie -> MovieResponse.builder()
                        .title(savedMovie.getTitle())
                        .slug(savedMovie.getSlug())
                        .build());
    }

    // Tüm liste
    @GetMapping
    public Flux<MovieResponse> getAll() {
        return movieService.findAll();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<MovieResponse>> getById(@PathVariable Long id) {
        return movieService.findById(id)
                .map(ResponseEntity::ok) // MovieResponse varsa 200 OK ile dön
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build())); // Hata varsa 404
    }


    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MovieResponse>> delete(@PathVariable Long id) {
        return movieService.deleteById(id)
                .map(response -> ResponseEntity.ok(response))
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }


    @GetMapping("/page")
    public Flux<MovieResponse> getMovies(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        return movieService.getMoviesByPage(page, size);
    }


}
