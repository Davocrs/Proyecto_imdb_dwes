package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Director. Tabla existente: directors (creada por imdb_dwes_entidades.sql).
 * Lado inverso de la relación muchos a muchos con Movie.
 */
@Entity
@Table(name = "directors")
@Getter
@Setter
@NoArgsConstructor
public class Director {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @ManyToMany(mappedBy = "directors")
    private Set<Movie> movies = new HashSet<>();
}
