package org.davidce.imdb.service;

import org.davidce.imdb.dto.MovieListDetailDto;
import org.davidce.imdb.dto.MovieSummaryDto;
import org.davidce.imdb.model.Movie;
import org.davidce.imdb.model.MovieList;
import org.davidce.imdb.repository.MovieListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class MovieListService {

    private final MovieListRepository movieListRepository;

    public MovieListService(MovieListRepository movieListRepository) {
        this.movieListRepository = movieListRepository;
    }

    public Optional<MovieListDetailDto> findDetailById(Long id) {
        return movieListRepository.findDetailById(id)
                .map(this::toDetailDto);
    }

    private MovieListDetailDto toDetailDto(MovieList list) {
        List<MovieSummaryDto> movies = list.getMovies().stream()
                .map(this::toSummaryDto)
                .sorted(Comparator.comparing(MovieSummaryDto::name, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        String ownerUsername = list.getOwner() != null ? list.getOwner().getUsername() : "";

        return new MovieListDetailDto(
                list.getId(),
                list.getName(),
                list.getDescription(),
                list.getCreatedAt(),
                ownerUsername,
                movies
        );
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
}