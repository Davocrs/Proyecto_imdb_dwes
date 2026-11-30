package com.credencia.imdb.repository;

import com.credencia.imdb.model.MovieList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovieListRepository extends JpaRepository<MovieList, Long> {

    Optional<MovieList> findByUserUsernameAndName(String username, String name);

    @Query("SELECT ml FROM MovieList ml LEFT JOIN FETCH ml.movies WHERE ml.user.username = :username AND ml.name = :name")
    Optional<MovieList> findByUserUsernameAndNameWithMovies(@Param("username") String username, @Param("name") String name);
}