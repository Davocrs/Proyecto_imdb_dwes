package org.davidce.imdb.dto;

public record ActorCreditDto(
        Integer movieId,
        String movieName,
        Integer year,
        String characterName
) {}
