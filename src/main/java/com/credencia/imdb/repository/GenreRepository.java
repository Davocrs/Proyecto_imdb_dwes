package com.credencia.imdb.repository;

import com.credencia.imdb.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    Optional<Genre> findByNameIgnoreCase(String name);

    @Query("SELECT DISTINCT g FROM Genre g LEFT JOIN FETCH g.movies WHERE LOWER(g.name) = LOWER(:name)")
    Optional<Genre> findByNameWithMovies(@Param("name") String name);
}
