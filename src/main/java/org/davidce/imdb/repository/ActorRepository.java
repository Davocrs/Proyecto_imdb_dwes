package org.davidce.imdb.repository;

import org.davidce.imdb.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Integer> {

    @Query("""
            SELECT DISTINCT a FROM Actor a
            LEFT JOIN FETCH a.roles r
            LEFT JOIN FETCH r.movie
            WHERE a.id = :id
            """)
    Optional<Actor> findDetailById(@Param("id") Integer id);
}