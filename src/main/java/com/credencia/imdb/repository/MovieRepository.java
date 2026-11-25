package com.credencia.imdb.repository;

import com.credencia.imdb.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    Optional<Movie> findByNameIgnoreCase(String name);

    List<Movie> findByYearBetweenOrderByYearAsc(Integer startYear, Integer endYear);

    List<Movie> findByRatingGreaterThanEqualOrderByRatingDesc(Float minRating);

    @Query("SELECT DISTINCT m FROM Movie m " +
            "LEFT JOIN FETCH m.directors " +
            "LEFT JOIN FETCH m.genres " +
            "LEFT JOIN FETCH m.roles r " +
            "LEFT JOIN FETCH r.actor " +
            "WHERE m.id = :id")
    Optional<Movie> findByIdWithAllDetails(@Param("id") Integer id);

    @Query("SELECT DISTINCT m FROM Movie m JOIN m.genres g WHERE LOWER(g.name) = LOWER(:genreName)")
    List<Movie> findByGenreName(@Param("genreName") String genreName);

    @Query("SELECT DISTINCT m FROM Movie m JOIN m.directors d WHERE LOWER(d.lastName) = LOWER(:lastName)")
    List<Movie> findByDirectorLastName(@Param("lastName") String lastName);
}