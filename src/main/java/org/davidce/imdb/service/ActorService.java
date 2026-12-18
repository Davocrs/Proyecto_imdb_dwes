package org.davidce.imdb.service;

import org.davidce.imdb.dto.ActorCreditDto;
import org.davidce.imdb.dto.ActorDetailDto;
import org.davidce.imdb.model.Actor;
import org.davidce.imdb.model.Role;
import org.davidce.imdb.repository.ActorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ActorService {

    private final ActorRepository actorRepository;

    public ActorService(ActorRepository actorRepository) {
        this.actorRepository = actorRepository;
    }

    public Optional<ActorDetailDto> findDetailById(Integer id) {
        return actorRepository.findDetailById(id)
                .map(this::toDetailDto);
    }

    private ActorDetailDto toDetailDto(Actor actor) {
        List<ActorCreditDto> credits = actor.getRoles().stream()
                .map(this::toCreditDto)
                .sorted(Comparator.comparing(ActorCreditDto::year, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ActorCreditDto::movieName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        String genderValue = actor.getGender() != null ? actor.getGender().name() : "";

        return new ActorDetailDto(
                actor.getId(),
                formatFullName(actor.getFirstName(), actor.getLastName()),
                genderValue,
                credits
        );
    }

    private ActorCreditDto toCreditDto(Role role) {
        var movie = role.getMovie();
        return new ActorCreditDto(
                movie.getId(),
                movie.getName(),
                movie.getYear(),
                role.getCharacterName()
        );
    }

    private String formatFullName(String firstName, String lastName) {
        String f = firstName == null ? "" : firstName.trim();
        String l = lastName == null ? "" : lastName.trim();
        return (f + " " + l).trim();
    }
}
