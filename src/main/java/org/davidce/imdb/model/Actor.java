package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Actor. Tabla existente: actors (creada por imdb_dwes_entidades.sql).
 * Se relaciona con Movie a través de la clase asociación Role.
 */
@Entity
@Table(name = "actors")
@Getter
@Setter
@NoArgsConstructor
public class Actor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    // La columna existente es char(1) con valores 'M' / 'F'.
    @Enumerated(EnumType.STRING)
    @Column(length = 1)
    private Gender gender;

    @OneToMany(mappedBy = "actor")
    private Set<Role> roles = new HashSet<>();
}
