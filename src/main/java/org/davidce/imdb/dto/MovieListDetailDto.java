package org.davidce.imdb.dto;

import java.time.LocalDateTime;
import java.util.List;

public record MovieListDetailDto(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt,
        String ownerUsername,
        List<MovieSummaryDto> movies
) {}