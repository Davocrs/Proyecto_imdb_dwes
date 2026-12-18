package org.davidce.imdb.repository;

import org.davidce.imdb.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    List<Genre> findAllByOrderByNameAsc();
}