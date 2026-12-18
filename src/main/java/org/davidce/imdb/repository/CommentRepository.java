package org.davidce.imdb.repository;

import org.davidce.imdb.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("""
            SELECT c FROM Comment c
            JOIN FETCH c.author
            WHERE c.movie.id = :movieId
            ORDER BY c.createdAt DESC
            """)
    List<Comment> findByMovieIdWithAuthor(@Param("movieId") Integer movieId);
}