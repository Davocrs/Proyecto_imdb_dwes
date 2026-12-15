package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Película. Tabla existente: movies (creada por imdb_dwes_entidades.sql).
 *
 * Relaciones:
 *  - Movie *--* Director  -> @ManyToMany; Hibernate crea la tabla intermedia movies_directors.
 *  - Movie *--* Genre     -> @ManyToMany; Hibernate crea la tabla intermedia movies_genres.
 *  - Movie 1--* Role      -> lado inverso de la clase asociación Role (reparto).
 *  - Movie 1--* Comment   -> lado inverso de los comentarios de usuarios.
 *  - Las listas de usuario (MovieList) apuntan a Movie; Movie no las conoce (unidireccional).
 *
 * Las colecciones son Set (no List): así Hibernate genera clave primaria compuesta
 * en las tablas intermedias, y el INSERT IGNORE del script de relaciones no duplica filas.
 */
@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
public class Movie {

    // Integer (no Long): la columna id existente es int(11). Las claves ajenas que genera
    // Hibernate deben tener el mismo tipo, o MariaDB rechaza la FK.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100)
    private String name;

    private Integer year;

    // Columna float que puede ser null (Batman Begins, Pirates of the Caribbean): Float, no primitivo.
    private Float rating;

    // La estrategia de nombres de Spring ya convierte posterUrl en poster_url;
    // se indica explícitamente para que se vea la correspondencia.
    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    // Lado propietario de la relación: aquí se define la tabla intermedia.
    @ManyToMany
    @JoinTable(
            name = "movies_directors",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "director_id"))
    private Set<Director> directors = new HashSet<>();

    // Lado propietario de la relación con Genre.
    @ManyToMany
    @JoinTable(
            name = "movies_genres",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id"))
    private Set<Genre> genres = new HashSet<>();

    // Borrado físico de películas: al borrar una Movie, Hibernate borra solo las filas de
    // movies_genres y movies_directors (las gestiona Movie). Su reparto y sus comentarios se
    // borran con ella gracias a CascadeType.REMOVE. Las listas no: MovieList es el lado
    // propietario de movie_lists_movies, así que el servicio quita antes la película de
    // cada lista que la contenga; si no, la clave ajena impide el borrado.
    @OneToMany(mappedBy = "movie", cascade = CascadeType.REMOVE)
    private Set<Role> cast = new HashSet<>();

    @OneToMany(mappedBy = "movie", cascade = CascadeType.REMOVE)
    private Set<Comment> comments = new HashSet<>();
}
