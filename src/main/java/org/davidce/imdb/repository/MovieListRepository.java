package org.davidce.imdb.repository;

import org.davidce.imdb.model.MovieList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovieListRepository extends JpaRepository<MovieList, Long> {

    @Query("""
            SELECT DISTINCT ml FROM MovieList ml
            LEFT JOIN FETCH ml.owner
            LEFT JOIN FETCH ml.movies
            WHERE ml.id = :id
            """)
    Optional<MovieList> findDetailById(@Param("id") Long id);
}