package org.davidce.imdb.dto;

import java.time.LocalDateTime;

public record CommentDto(
        Long id,
        String text,
        String authorUsername,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
