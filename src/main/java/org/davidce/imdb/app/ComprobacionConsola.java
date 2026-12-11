package org.davidce.imdb.app;

import com.credencia.imdb.model.*;
import com.credencia.imdb.repository.*;
import jakarta.persistence.EntityManager;
import org.davidce.imdb.model.*;
import org.davidce.imdb.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ComprobacionConsola implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final ActorRepository actorRepository;
    private final DirectorRepository directorRepository;
    private final GenreRepository genreRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final MovieListRepository movieListRepository;
    private final EntityManager entityManager;

    public ComprobacionConsola(MovieRepository movieRepository,
                               ActorRepository actorRepository,
                               DirectorRepository directorRepository,
                               GenreRepository genreRepository,
                               RoleRepository roleRepository,
                               UserRepository userRepository,
                               CommentRepository commentRepository,
                               MovieListRepository movieListRepository,
                               EntityManager entityManager) {
        this.movieRepository = movieRepository;
        this.actorRepository = actorRepository;
        this.directorRepository = directorRepository;
        this.genreRepository = genreRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.movieListRepository = movieListRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // == 1 · Ficha de la película con id 207992 ==
        System.out.println("== 1 · Ficha de la película con id 207992 ==");
        Movie matrix = movieRepository.findByIdWithDirectorsAndGenres(207992)
                .orElseThrow(() -> new IllegalStateException("No se encontró la película 207992"));
        String generos = matrix.getGenres().stream()
                .map(Genre::getName)
                .sorted()
                .collect(Collectors.joining(", "));
        String directores = matrix.getDirectors().stream()
                .map(d -> d.getFirstName() + " " + d.getLastName())
                .sorted()
                .collect(Collectors.joining(", "));
        System.out.printf("Título: %s | Año: %d | Nota: %.1f%n", matrix.getName(), matrix.getYear(), matrix.getRating());
        System.out.println("Géneros: " + generos);
        System.out.println("Directores: " + directores);
        System.out.println();

        // == 2 · Reparto de la película 207992 ordenado por apellido ==
        System.out.println("== 2 · Reparto de la película 207992 ordenado por apellido ==");
        List<Role> repartoMatrix = roleRepository.findByMovieIdOrderByActorLastName(207992);
        System.out.println("Total de papeles: " + repartoMatrix.size());
        repartoMatrix.forEach(r ->
                System.out.printf("- %s %s (%s)%n", r.getActor().getFirstName(), r.getActor().getLastName(), r.getRole()));
        System.out.println();

        // == 3 · Filmografía de Kevin Bacon ==
        System.out.println("== 3 · Filmografía de Kevin Bacon ==");
        List<Role> filmografiaBacon = roleRepository.findByActorNameOrderByMovieYear("Kevin", "Bacon");
        System.out.println("Total de películas: " + filmografiaBacon.size());
        filmografiaBacon.forEach(r ->
                System.out.printf("- %s (%d) -> %s%n", r.getMovie().getName(), r.getMovie().getYear(), r.getRole()));
        System.out.println();

        // == 4 · Películas de Quentin Tarantino ordenadas por año ==
        System.out.println("== 4 · Películas de Quentin Tarantino ordenadas por año ==");
        List<Movie> tarantinoMovies = movieRepository.findByDirectorsFirstNameAndDirectorsLastNameOrderByYearAsc("Quentin", "Tarantino");
        tarantinoMovies.forEach(m ->
                System.out.printf("- %s (%d)%n", m.getName(), m.getYear()));
        System.out.println();

        // == 5 · Películas del género Sci-Fi de mayor a menor nota ==
        System.out.println("== 5 · Películas del género Sci-Fi de mayor a menor nota ==");
        List<Movie> sciFiMovies = movieRepository.findByGenresNameOrderByRatingDesc("Sci-Fi");
        System.out.println("Total de películas Sci-Fi: " + sciFiMovies.size());
        sciFiMovies.forEach(m ->
                System.out.printf("- %s (%.1f)%n", m.getName(), m.getRating()));
        System.out.println();

        // == 6 · Top 10 películas con mejor nota (desempate por título) ==
        System.out.println("== 6 · Top 10 películas con mejor nota (desempate por título) ==");
        List<Movie> top10 = movieRepository.findTop10ByRatingIsNotNullOrderByRatingDescNameAsc();
        for (int i = 0; i < top10.size(); i++) {
            Movie m = top10.get(i);
            System.out.printf("%d. %s (%.1f)%n", i + 1, m.getName(), m.getRating());
        }
        System.out.println();

        // == 7 · Películas sin nota ==
        System.out.println("== 7 · Películas sin nota ==");
        movieRepository.findByRatingIsNull().forEach(m ->
                System.out.printf("- %s (%d)%n", m.getName(), m.getYear()));
        System.out.println();

        // == 8 · Películas cuyo título contiene «the» ==
        System.out.println("== 8 · Películas cuyo título contiene «the» ==");
        List<Movie> moviesWithThe = movieRepository.findByNameContainingIgnoreCase("the");
        System.out.println("Total encontradas: " + moviesWithThe.size());
        moviesWithThe.forEach(m ->
                System.out.printf("- %s (%d)%n", m.getName(), m.getYear()));
        System.out.println();

        // == 9 · Datos de prueba (usuario prueba, comentario y lista Ciencia ficción) ==
        System.out.println("== 9 · Datos de prueba (usuario, comentario y lista) ==");
        User prueba = userRepository.findByUsername("prueba").orElseGet(() ->
                userRepository.save(new User("prueba", "prueba@imdb.local", "1234", UserRole.USER, true))
        );

        if (!commentRepository.existsByUserUsernameAndMovieId("prueba", 207992)) {
            Comment c = new Comment("Clásico imprescindible de ciencia ficción.", prueba, matrix);
            matrix.getComments().add(c);
            prueba.getComments().add(c);
            commentRepository.save(c);
        }

        MovieList listaSciFi = movieListRepository.findByUserUsernameAndName("prueba", "Ciencia ficción")
                .orElseGet(() -> {
                    MovieList ml = new MovieList("Ciencia ficción", "Mejores películas Sci-Fi", prueba);
                    sciFiMovies.forEach(ml::addMovie);
                    prueba.getMovieLists().add(ml);
                    return movieListRepository.save(ml);
                });

        entityManager.flush();
        entityManager.clear();

        MovieList listaLeida = movieListRepository.findByUserUsernameAndNameWithMovies("prueba", "Ciencia ficción")
                .orElseThrow();
        List<Comment> comentariosMatrix = commentRepository.findByMovieId(207992);
        System.out.println("Usuario: " + prueba.getUsername() + " (rol: " + prueba.getUserRole() + ")");
        System.out.println("Películas en la lista '" + listaLeida.getName() + "': " + listaLeida.getMovies().size());
        System.out.println("Comentarios en película 207992: " + comentariosMatrix.size());
        System.out.println();

        // == 10 · Crear y borrar película de prueba ==
        System.out.println("== 10 · Crear y borrar película de prueba ==");
        Actor kevinBacon = actorRepository.findByFirstNameAndLastName("Kevin", "Bacon").orElseThrow();
        Director tarantino = directorRepository.findByFirstNameAndLastName("Quentin", "Tarantino").orElseThrow();
        Genre sciFi = genreRepository.findByNameIgnoreCase("Sci-Fi").orElseThrow();
        User userPrueba = userRepository.findByUsername("prueba").orElseThrow();
        MovieList listaUsuario = movieListRepository.findByUserUsernameAndNameWithMovies("prueba", "Ciencia ficción").orElseThrow();

        Movie tempMovie = new Movie("Película Temporal DWES", 2026, 7.5f, "https://example.com/temp.jpg");
        tempMovie.addDirector(tarantino);
        tempMovie.addGenre(sciFi);
        tempMovie = movieRepository.save(tempMovie);

        Role tempRole = new Role(kevinBacon, tempMovie, "Personaje Temporal");
        tempMovie.getRoles().add(tempRole);
        kevinBacon.getRoles().add(tempRole);
        roleRepository.save(tempRole);

        Comment tempComment = new Comment("Comentario temporal de prueba.", userPrueba, tempMovie);
        tempMovie.getComments().add(tempComment);
        userPrueba.getComments().add(tempComment);
        commentRepository.save(tempComment);

        listaUsuario.addMovie(tempMovie);
        movieListRepository.save(listaUsuario);

        entityManager.flush();
        entityManager.clear();

        int pelisBaconAntes = roleRepository.findByActorNameOrderByMovieYear("Kevin", "Bacon").size();
        int pelisListaAntes = movieListRepository.findByUserUsernameAndNameWithMovies("prueba", "Ciencia ficción")
                .orElseThrow().getMovies().size();
        System.out.printf("Antes del borrado -> Kevin Bacon: %d películas | Lista 'Ciencia ficción': %d películas%n",
                pelisBaconAntes, pelisListaAntes);

        // Limpiamos primero la referencia en la lista (MovieList es el lado propietario de movie_lists_movies)
        MovieList listaParaLimpiar = movieListRepository.findByUserUsernameAndNameWithMovies("prueba", "Ciencia ficción").orElseThrow();
        Movie movieParaBorrar = movieRepository.findById(tempMovie.getId()).orElseThrow();
        listaParaLimpiar.removeMovie(movieParaBorrar);
        movieListRepository.save(listaParaLimpiar);

        // Borramos la película (la cascada elimina automáticamente su reparto y sus comentarios)
        movieRepository.delete(movieParaBorrar);

        entityManager.flush();
        entityManager.clear();

        int pelisBaconDespues = roleRepository.findByActorNameOrderByMovieYear("Kevin", "Bacon").size();
        int pelisListaDespues = movieListRepository.findByUserUsernameAndNameWithMovies("prueba", "Ciencia ficción")
                .orElseThrow().getMovies().size();
        boolean existeRol = roleRepository.existsById(tempRole.getId());
        boolean existeComentario = commentRepository.existsById(tempComment.getId());

        System.out.printf("Después del borrado -> Kevin Bacon: %d películas | Lista 'Ciencia ficción': %d películas%n",
                pelisBaconDespues, pelisListaDespues);
        System.out.println("¿Existe el papel de prueba tras borrar?: " + existeRol);
        System.out.println("¿Existe el comentario de prueba tras borrar?: " + existeComentario);
    }
}