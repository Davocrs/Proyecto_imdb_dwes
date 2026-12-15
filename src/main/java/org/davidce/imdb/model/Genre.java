package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Género cinematográfico. Tabla existente: genres (creada por imdb_dwes_entidades.sql
 * con los 16 géneros de los datos: Action, Adventure, ..., War).
 *
 * Lado inverso de la relación muchos a muchos con Movie; la tabla intermedia
 * movies_genres la crea Hibernate a partir de Movie.genres.
 */
@Entity
@Table(
        name = "genres",
        // Mismo nombre que la clave única del script, para que Hibernate no cree otra.
        uniqueConstraints = @UniqueConstraint(name = "uk_genres_name", columnNames = "name"))
@Getter
@Setter
@NoArgsConstructor
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @ManyToMany(mappedBy = "genres")
    private Set<Movie> movies = new HashSet<>();
}
