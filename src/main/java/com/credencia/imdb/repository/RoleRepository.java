package com.credencia.imdb.repository;

import com.credencia.imdb.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    @Query("SELECT r FROM Role r JOIN FETCH r.actor JOIN FETCH r.movie WHERE r.movie.id = :movieId")
    List<Role> findByMovieIdWithActor(@Param("movieId") Integer movieId);

    @Query("SELECT r FROM Role r JOIN FETCH r.actor JOIN FETCH r.movie WHERE LOWER(r.role) LIKE LOWER(CONCAT('%', :roleName, '%'))")
    List<Role> findByRoleContainingWithDetails(@Param("roleName") String roleName);
}