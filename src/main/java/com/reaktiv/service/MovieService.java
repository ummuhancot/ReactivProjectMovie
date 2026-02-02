package com.reaktiv.service;


import com.reaktiv.entity.Movie;
import com.reaktiv.exception.ResourceNotFoundException;
import com.reaktiv.payload.mappers.MovieMapper;
import com.reaktiv.payload.messages.ErrorMessages;
import com.reaktiv.payload.request.MovieRequest;
import com.reaktiv.payload.response.MovieResponse;
import com.reaktiv.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;


    public Mono<MovieResponse> save(MovieRequest movie) {
        Movie movieEntity = movieMapper.mapMovieRequestToMovie(movie);
        return movieRepository.save(movieEntity)
                .map(savedMovie -> movieMapper.mapMovieToMovieResponse(savedMovie));
    }

    public Flux<MovieResponse> saveAll(Flux<MovieRequest> movies) {
        return movies
                .map(movieMapper::mapMovieRequestToMovie) // MovieRequest -> Movie
                .flatMap(movieRepository::save) // Mono<Movie>
                .map(movieMapper::mapMovieToMovieResponse); // Movie -> MovieResponse

    }

    public Flux<MovieResponse> findAll() {
        return movieRepository.findAll()
                .map(movieMapper::mapMovieToMovieResponse);
    }

    public Mono<MovieResponse> findById(Long id) {
        return movieRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(ErrorMessages.MOVIE_NOT_FOUND + id)))
                .map(movieMapper::mapMovieToMovieResponse);
    }


    public Mono<MovieResponse> deleteById(Long id) {
        return movieRepository.findById(id) // Mono<Movie>
                .switchIfEmpty(Mono.error(new RuntimeException(ErrorMessages.MOVIE_NOT_FOUND + id)))
                .flatMap(movie -> {
                    MovieResponse response = movieMapper.mapMovieToMovieResponse(movie);
                    return movieRepository.delete(movie) // Mono<Void>
                            .then(Mono.just(response)); // delete tamamlandıktan sonra response dön
                });
    }




    public Flux<MovieResponse> getMoviesByPage(int page, int size) {
        int offset = page * size; // page = 0 -> ilk sayfa
        return movieRepository.findAll()
                .skip(offset)
                .take(size)
                .map(movieMapper::mapMovieToMovieResponse);
    }

}
