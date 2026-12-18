package org.davidce.imdb.dto;

import java.util.List;

public record DirectorDetailDto(
        Integer id,
        String fullName,
        List<MovieSummaryDto> movies
) {}