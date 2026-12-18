package org.davidce.imdb.repository;

import org.davidce.imdb.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    List<Movie> findAllByOrderByRatingDescNameAsc();

    @Query("""
            SELECT DISTINCT m FROM Movie m
            LEFT JOIN FETCH m.directors
            LEFT JOIN FETCH m.genres
            LEFT JOIN FETCH m.cast r
            LEFT JOIN FETCH r.actor
            LEFT JOIN FETCH m.comments c
            LEFT JOIN FETCH c.author
            WHERE m.id = :id
            """)
    Optional<Movie> findDetailById(@Param("id") Integer id);
}