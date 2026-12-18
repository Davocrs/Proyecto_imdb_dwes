package org.davidce.imdb.service;

import org.davidce.imdb.dto.CastMemberDto;
import org.davidce.imdb.dto.CommentDto;
import org.davidce.imdb.dto.MovieDetailDto;
import org.davidce.imdb.dto.MovieSummaryDto;
import org.davidce.imdb.model.Comment;
import org.davidce.imdb.model.Movie;
import org.davidce.imdb.model.Role;
import org.davidce.imdb.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieSummaryDto> findAllOrdered() {
        return movieRepository.findAllByOrderByRatingDescNameAsc()
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    public Optional<MovieDetailDto> findDetailById(Integer id) {
        return movieRepository.findDetailById(id)
                .map(this::toDetailDto);
    }

    private MovieSummaryDto toSummaryDto(Movie movie) {
        return new MovieSummaryDto(
                movie.getId(),
                movie.getName(),
                movie.getYear(),
                movie.getRating(),
                movie.getPosterUrl()
        );
    }

    private MovieDetailDto toDetailDto(Movie movie) {
        List<String> genres = movie.getGenres().stream()
                .map(g -> g.getName())
                .sorted()
                .toList();

        List<String> directors = movie.getDirectors().stream()
                .map(d -> formatFullName(d.getFirstName(), d.getLastName()))
                .sorted()
                .toList();

        List<CastMemberDto> cast = movie.getCast().stream()
                .map(this::toCastMemberDto)
                .sorted(Comparator.comparing(CastMemberDto::actorFullName))
                .toList();

        List<CommentDto> comments = movie.getComments().stream()
                .map(this::toCommentDto)
                .sorted(Comparator.comparing(CommentDto::createdAt).reversed())
                .toList();

        return new MovieDetailDto(
                movie.getId(),
                movie.getName(),
                movie.getYear(),
                movie.getRating(),
                movie.getPosterUrl(),
                genres,
                directors,
                cast,
                comments
        );
    }

    private CastMemberDto toCastMemberDto(Role role) {
        String fullName = formatFullName(role.getActor().getFirstName(), role.getActor().getLastName());
        return new CastMemberDto(
                role.getActor().getId(),
                fullName,
                role.getCharacterName()
        );
    }

    private CommentDto toCommentDto(Comment comment) {
        return new CommentDto(
                comment.getId(),
                comment.getText(),
                comment.getAuthor().getUsername(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }

    private String formatFullName(String firstName, String lastName) {
        String f = firstName == null ? "" : firstName.trim();
        String l = lastName == null ? "" : lastName.trim();
        return (f + " " + l).trim();
    }
}