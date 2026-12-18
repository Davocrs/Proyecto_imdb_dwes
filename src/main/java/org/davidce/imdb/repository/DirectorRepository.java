package org.davidce.imdb.repository;

import org.davidce.imdb.model.Director;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DirectorRepository extends JpaRepository<Director, Integer> {

    @Query("""
            SELECT DISTINCT d FROM Director d
            LEFT JOIN FETCH d.movies
            WHERE d.id = :id
            """)
    Optional<Director> findDetailById(@Param("id") Integer id);
}