package org.davidce.imdb.service;

import org.davidce.imdb.dto.DirectorDetailDto;
import org.davidce.imdb.dto.MovieSummaryDto;
import org.davidce.imdb.model.Director;
import org.davidce.imdb.model.Movie;
import org.davidce.imdb.repository.DirectorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DirectorService {

    private final DirectorRepository directorRepository;

    public DirectorService(DirectorRepository directorRepository) {
        this.directorRepository = directorRepository;
    }

    public Optional<DirectorDetailDto> findDetailById(Integer id) {
        return directorRepository.findDetailById(id)
                .map(this::toDetailDto);
    }

    private DirectorDetailDto toDetailDto(Director director) {
        List<MovieSummaryDto> movies = director.getMovies().stream()
                .map(this::toSummaryDto)
                .sorted(Comparator.comparing(MovieSummaryDto::year, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(MovieSummaryDto::name, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        return new DirectorDetailDto(
                director.getId(),
                formatFullName(director.getFirstName(), director.getLastName()),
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

    private String formatFullName(String firstName, String lastName) {
        String f = firstName == null ? "" : firstName.trim();
        String l = lastName == null ? "" : lastName.trim();
        return (f + " " + l).trim();
    }
}
