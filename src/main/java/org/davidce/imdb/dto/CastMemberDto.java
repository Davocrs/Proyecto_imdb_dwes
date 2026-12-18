package org.davidce.imdb.dto;

public record CastMemberDto(
        Integer actorId,
        String actorFullName,
        String characterName
) {}
