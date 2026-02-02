package com.reaktiv.payload.mappers;

import com.reaktiv.entity.Movie;
import com.reaktiv.payload.request.MovieRequest;
import com.reaktiv.payload.response.MovieResponse;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    // Movie -> MovieResponse
    public MovieResponse mapMovieToMovieResponse(Movie movie) {
        if (movie == null) return null;
        return MovieResponse.builder()
                .title(movie.getTitle())
                .slug(movie.getSlug())
                .build();
    }

    // MovieRequest -> Movie
    public Movie mapMovieRequestToMovie(MovieRequest request) {
        if (request == null) return null;
        return Movie.builder()
                .title(request.getTitle())
                .slug(request.getSlug())
                .build();
    }
}
