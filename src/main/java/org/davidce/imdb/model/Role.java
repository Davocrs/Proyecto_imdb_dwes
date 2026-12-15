package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Papel de un actor en una película: clase asociación entre Actor y Movie
 * con un atributo propio (el nombre del personaje).
 *
 * Tabla creada por Hibernate: roles (id, actor_id, movie_id, role).
 *
 * Tiene id propio. La restricción única (actor_id, movie_id, role) recoge la regla
 * de negocio (un actor no repite el mismo papel en la misma película) y permite que
 * el INSERT IGNORE del script de relaciones no duplique filas en cada arranque.
 * Un mismo actor sí puede tener varios papeles distintos en una película.
 */
@Entity
@Table(
        name = "roles",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_roles_actor_movie_role",
                columnNames = {"actor_id", "movie_id", "role"}))
@Getter
@Setter
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", nullable = false)
    private Actor actor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    // En los datos hay papeles sin nombre (cadena vacía), pero nunca null.
    @Column(name = "role", length = 100, nullable = false)
    private String characterName;
}
