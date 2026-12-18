package org.davidce.imdb.dto;

public record MovieSummaryDto(
        Integer id,
        String name,
        Integer year,
        Float rating,
        String posterUrl
) {}