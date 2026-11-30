package com.credencia.imdb.repository;

import com.credencia.imdb.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    // Reparto de una película ordenado por apellido del actor
    @Query("SELECT r FROM Role r JOIN FETCH r.actor a WHERE r.movie.id = :movieId ORDER BY a.lastName ASC, a.firstName ASC")
    List<Role> findByMovieIdOrderByActorLastName(@Param("movieId") Integer movieId);

    // Filmografía de un actor (película, año y papel) ordenada por año
    @Query("SELECT r FROM Role r JOIN FETCH r.movie m WHERE r.actor.firstName = :firstName AND r.actor.lastName = :lastName ORDER BY m.year ASC")
    List<Role> findByActorNameOrderByMovieYear(@Param("firstName") String firstName, @Param("lastName") String lastName);
}