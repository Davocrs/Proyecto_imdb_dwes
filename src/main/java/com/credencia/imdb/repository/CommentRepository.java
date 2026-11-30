package com.credencia.imdb.repository;

import com.credencia.imdb.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByMovieId(Integer movieId);

    boolean existsByUserUsernameAndMovieId(String username, Integer movieId);
}
