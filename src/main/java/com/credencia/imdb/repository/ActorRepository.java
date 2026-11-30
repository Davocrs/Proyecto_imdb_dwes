package com.credencia.imdb.repository;

import com.credencia.imdb.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Integer> {

    Optional<Actor> findByFirstNameAndLastName(String firstName, String lastName);
}