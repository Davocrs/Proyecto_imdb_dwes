package com.credencia.imdb.repository;

import com.credencia.imdb.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    @Query("SELECT DISTINCT m FROM Movie m " +
            "LEFT JOIN FETCH m.directors " +
            "LEFT JOIN FETCH m.genres " +
            "WHERE m.id = :id")
    Optional<Movie> findByIdWithDirectorsAndGenres(@Param("id") Integer id);

    // Películas de Quentin Tarantino, ordenadas por año
    List<Movie> findByDirectorsFirstNameAndDirectorsLastNameOrderByYearAsc(String firstName, String lastName);

    // Películas del género Sci-Fi, de mayor a menor nota
    List<Movie> findByGenresNameOrderByRatingDesc(String genreName);

    // Las 10 películas con mejor nota; si empatan, por título
    List<Movie> findTop10ByRatingIsNotNullOrderByRatingDescNameAsc();

    // Películas sin nota
    List<Movie> findByRatingIsNull();

    // Películas cuyo título contiene «the», sin distinguir mayúsculas
    List<Movie> findByNameContainingIgnoreCase(String text);
}