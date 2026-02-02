package com.reaktiv.repository;

import com.reaktiv.entity.Movie;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface MovieRepository extends ReactiveCrudRepository<Movie, Long> {
    @Query("SELECT * FROM movies ORDER BY id LIMIT :limit OFFSET :offset")
    Flux<Movie> findMoviesWithPagination(@Param("limit") int limit,
                                         @Param("offset") int offset);
}