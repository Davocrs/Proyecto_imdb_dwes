package org.davidce.imdb.dto;

import java.time.LocalDateTime;
import java.util.List;

public record MovieDetailDto(
        Integer id,
        String name,
        Integer year,
        Float rating,
        String posterUrl,
        List<String> genres,
        List<String> directors,
        List<CastMemberDto> cast,
        List<CommentDto> comments
) {}
