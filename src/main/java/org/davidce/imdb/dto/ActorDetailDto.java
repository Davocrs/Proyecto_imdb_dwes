package org.davidce.imdb.dto;

import java.util.List;

public record ActorDetailDto(
        Integer id,
        String fullName,
        String gender,
        List<ActorCreditDto> credits
) {}