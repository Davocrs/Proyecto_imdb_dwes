package com.credencia.imdb.repository;

import com.credencia.imdb.model.Director;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DirectorRepository extends JpaRepository<Director, Integer> {

    List<Director> findByLastNameIgnoreCase(String lastName);

    @Query("SELECT DISTINCT d FROM Director d LEFT JOIN FETCH d.movies WHERE d.id = :id")
    Optional<Director> findByIdWithMovies(@Param("id") Integer id);
}