package com.credencia.imdb.repository;

import com.credencia.imdb.model.Actor;
import com.credencia.imdb.model.Gender;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Integer> {

    List<Actor> findByGender(Gender gender);

    List<Actor> findByLastNameContainingIgnoreCase(String lastName);

    @Query("SELECT DISTINCT a FROM Actor a LEFT JOIN FETCH a.roles r LEFT JOIN FETCH r.movie WHERE a.id = :id")
    Optional<Actor> findByIdWithRoles(@Param("id") Integer id);
}