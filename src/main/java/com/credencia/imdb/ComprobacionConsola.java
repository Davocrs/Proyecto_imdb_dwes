package com.credencia.imdb;

import com.credencia.imdb.model.*;
import com.credencia.imdb.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ComprobacionConsola implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final ActorRepository actorRepository;
    private final DirectorRepository directorRepository;
    private final GenreRepository genreRepository;
    private final RoleRepository roleRepository;

    public ComprobacionConsola(MovieRepository movieRepository,
                               ActorRepository actorRepository,
                               DirectorRepository directorRepository,
                               GenreRepository genreRepository,
                               RoleRepository roleRepository) {
        this.movieRepository = movieRepository;
        this.actorRepository = actorRepository;
        this.directorRepository = directorRepository;
        this.genreRepository = genreRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        System.out.println("\n========================================================");
        System.out.println("   COMPROBACIÓN DE ENTIDADES Y REPOSITORIOS - IMDb DWES ");
        System.out.println("========================================================\n");

        // 1. Conteo total de registros cargados
        System.out.println("1. Conteo inicial de registros:");
        System.out.printf("   - Películas: %d | Actores: %d | Directores: %d | Géneros: %d | Roles: %d%n%n",
                movieRepository.count(),
                actorRepository.count(),
                directorRepository.count(),
                genreRepository.count(),
                roleRepository.count());

        // 2. Ficha completa de una película con directores, géneros y reparto (Pulp Fiction -> ID 267038)
        System.out.println("2. Ficha completa de 'Pulp Fiction' (ID 267038):");
        movieRepository.findByIdWithAllDetails(267038).ifPresent(movie -> {
            System.out.println("   Título: " + movie.getName() + " (" + movie.getYear() + ") - Rating: " + movie.getRating());
            System.out.println("   Carátula: " + movie.getPosterUrl());
            System.out.print("   Directores: ");
            movie.getDirectors().forEach(d -> System.out.print(d.getFirstName() + " " + d.getLastName() + "; "));
            System.out.print("\n   Géneros: ");
            movie.getGenres().forEach(g -> System.out.print(g.getName() + "; "));
            System.out.println("\n   Primeros 5 papeles del reparto:");
            movie.getRoles().stream().limit(5).forEach(r ->
                    System.out.println("     * " + r.getActor().getFirstName() + " " + r.getActor().getLastName()
                            + " -> '" + r.getRole() + "'"));
        });
        System.out.println();

        // 3. Películas con nota >= 8.5 ordenadas de mayor a menor
        System.out.println("3. Top películas con rating >= 8.5:");
        movieRepository.findByRatingGreaterThanEqualOrderByRatingDesc(8.5f)
                .forEach(m -> System.out.println("   - " + m.getName() + " (" + m.getYear() + ") -> " + m.getRating()));
        System.out.println();

        // 4. Películas estrenadas entre 1994 y 1999
        System.out.println("4. Películas estrenadas entre 1994 y 1999:");
        movieRepository.findByYearBetweenOrderByYearAsc(1994, 1999)
                .forEach(m -> System.out.println("   - [" + m.getYear() + "] " + m.getName()));
        System.out.println();

        // 5. Películas por género (Sci-Fi)
        System.out.println("5. Películas del género 'Sci-Fi':");
        movieRepository.findByGenreName("Sci-Fi")
                .forEach(m -> System.out.println("   - " + m.getName() + " (" + m.getYear() + ")"));
        System.out.println();

        // 6. Películas dirigidas por Tarantino
        System.out.println("6. Películas dirigidas por 'Tarantino':");
        movieRepository.findByDirectorLastName("Tarantino")
                .forEach(m -> System.out.println("   - " + m.getName() + " (" + m.getYear() + ")"));
        System.out.println();

        // 7. Filmografía de un actor con sus personajes (Keanu Reeves -> ID 393411)
        System.out.println("7. Papeles de Keanu Reeves (ID 393411):");
        actorRepository.findByIdWithRoles(393411).ifPresent(actor ->
                actor.getRoles().forEach(r ->
                        System.out.println("   - En '" + r.getMovie().getName() + "' interpreta a: " + r.getRole())));
        System.out.println();

        // 8. Conteo de actores y actrices por enumerado Gender
        System.out.println("8. Distribución por género (Enum Gender):");
        System.out.println("   - Hombres (Gender.M): " + actorRepository.findByGender(Gender.M).size());
        System.out.println("   - Mujeres (Gender.F): " + actorRepository.findByGender(Gender.F).size());
        System.out.println();

        // 9. Búsqueda de personajes que contengan 'Neo' o 'Agent'
        System.out.println("9. Búsqueda de roles que contienen 'Agent':");
        List<Role> agentRoles = roleRepository.findByRoleContainingWithDetails("Agent");
        agentRoles.forEach(r -> System.out.println("   - " + r.getRole() + " ("
                + r.getActor().getFirstName() + " " + r.getActor().getLastName()
                + " en " + r.getMovie().getName() + ")"));
        System.out.println();

        // 10. Prueba CRUD completa (Alta, Modificación y Borrado) sobre una película de prueba
        System.out.println("10. Prueba CRUD (Crear -> Actualizar -> Eliminar película temporal):");
        Movie testMovie = new Movie("Inception (Test DWES)", 2010, 8.8f, "https://example.com/inception.jpg");
        directorRepository.findByLastNameIgnoreCase("Nolan").stream().findFirst().ifPresent(testMovie::addDirector);
        genreRepository.findByNameIgnoreCase("Sci-Fi").ifPresent(testMovie::addGenre);

        Movie saved = movieRepository.save(testMovie);
        System.out.println("   -> Creada con ID: " + saved.getId() + " | Rating: " + saved.getRating());

        saved.setRating(9.1f);
        movieRepository.save(saved);
        System.out.println("   -> Rating actualizado a: " + movieRepository.findById(saved.getId()).orElseThrow().getRating());

        movieRepository.delete(saved);
        System.out.println("   -> Eliminada correctamente. ¿Existe tras borrar?: " + movieRepository.existsById(saved.getId()));

        System.out.println("\n========================================================");
        System.out.println("   FIN DE LAS COMPROBACIONES                            ");
        System.out.println("========================================================\n");
    }
}