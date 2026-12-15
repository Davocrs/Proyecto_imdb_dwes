package org.davidce.imdb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Usuario registrado (USER) o administrador (ADMIN). Tabla creada por Hibernate: users.
 * Se llama "users" porque USER es palabra reservada en varios SGBD.
 *
 * Los visitantes sin login no son usuarios: no tienen fila en esta tabla.
 * El administrador solo gestiona: no comenta ni crea listas (regla del servicio).
 *
 * Borrado lógico: dar de baja a un usuario pone active = false. Sigue en la tabla,
 * sus comentarios se conservan y el administrador puede reactivarlo. En la UT5,
 * Spring Security usará este campo para impedir que inicie sesión.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false, length = 10)
    private UserRole userRole = UserRole.USER;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "author")
    private Set<Comment> comments = new HashSet<>();

    @OneToMany(mappedBy = "owner")
    private Set<MovieList> lists = new HashSet<>();
}
