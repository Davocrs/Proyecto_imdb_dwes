package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Lista de películas que crea un usuario registrado. Tablas creadas por Hibernate:
 * movie_lists y movie_lists_movies.
 *
 * Puede crearse vacía o a partir del resultado de una búsqueda; en ese caso es una
 * copia del resultado (no guarda los filtros). Un usuario puede tener varias listas,
 * pero no dos con el mismo nombre. El Set impide repetir una película en la lista.
 */
@Entity
@Table(
        name = "movie_lists",
        uniqueConstraints = @UniqueConstraint(name = "uk_list_owner_name", columnNames = {"user_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
public class MovieList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    // Opcional.
    @Column(length = 500)
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @ManyToMany
    @JoinTable(
            name = "movie_lists_movies",
            joinColumns = @JoinColumn(name = "list_id"),
            inverseJoinColumns = @JoinColumn(name = "movie_id"))
    private Set<Movie> movies = new HashSet<>();
}
