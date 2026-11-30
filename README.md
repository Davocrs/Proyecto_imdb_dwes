# Proyecto `imdb_dwes` · Entrega 1 (UT2 · Acceso a datos con JPA)

Mapeo objeto-relacional con Spring Boot y Spring Data JPA sobre MariaDB del modelo de dominio de **IMDb (`imdb_dwes`)**, junto con una clase de consola (`ComprobacionConsola`) que valida el esquema, la carga de datos en dos fases y las diez consultas de comprobación.

---

## 1. Cómo arrancar

### Requisitos previos
* **JDK 21** (o superior compatible con Spring Boot 3.x)
* **Maven** (o el wrapper incluido `./mvnw` / `mvnw.cmd`)
* **MariaDB** en ejecución en `localhost:3306`

### Pasos de puesta en marcha
1. **Crear la base de datos y las tablas principales:** abrir el cliente SQL conectado a MariaDB y ejecutar íntegro el script `imdb_dwes_entidades.sql` (elimina `imdb_dwes` si existía, la crea de nuevo y carga `actors`, `directors`, `genres` y `movies`).
2. **Configurar credenciales en `src/main/resources/application.properties`:** ajustar `spring.datasource.username` y `spring.datasource.password` con el usuario y contraseña de tu instancia local de MariaDB. Verificar que `imdb_dwes_relaciones.sql` está dentro de `src/main/resources/`.
3. **Arrancar la aplicación:** ejecutar `ProyectoImdbDwesEntrega1Application`.
   * Hibernate (`spring.jpa.hibernate.ddl-auto=update`) creará automáticamente las tablas restantes (`movies_directors`, `movies_genres`, `roles`, `users`, `comments`, `movie_lists` y `movie_lists_movies`).
   * Spring ejecutará automáticamente `imdb_dwes_relaciones.sql` (`spring.sql.init.mode=always`) cargando las relaciones iniciales.
   * A continuación, `ComprobacionConsola` lanzará las 10 comprobaciones por consola.

---

## 2. Qué hace

* **Modelo JPA (`com.credencia.imdb.model`):** mapea las 8 entidades del dominio (`Movie`, `Director`, `Actor`, `Genre`, `Role`, `User`, `Comment`, `MovieList`) y los enumerados `Gender` (`M`, `F`) y `UserRole` (`USER`, `ADMIN`) con sus restricciones de unicidad, longitudes, nulabilidad e integridad referencial.
* **Repositorios Spring Data JPA (`com.credencia.imdb.repository`):** un repositorio por entidad (`MovieRepository`, `DirectorRepository`, `ActorRepository`, `GenreRepository`, `RoleRepository`, `UserRepository`, `CommentRepository`, `MovieListRepository`) utilizando consultas derivadas por nombre de método y consultas JPQL con `JOIN FETCH`.
* **Comprobación por consola (`com.credencia.imdb.app.ComprobacionConsola`):** `CommandLineRunner` que ejecuta 10 pruebas secuenciales de lectura, inserción idempotente y borrado con cascada.

---

## 3. Cómo se prueba

1. Ejecutar `imdb_dwes_entidades.sql` desde cero y arrancar `ProyectoImdbDwesEntrega1Application`.
2. Comprobar en MariaDB que las tablas intermedias iniciales contienen exactamente:
   * `movies_directors`: **41** filas
   * `movies_genres`: **103** filas
   * `roles`: **1.989** filas
   *(Si se detiene y se vuelve a arrancar la aplicación, las cifras no se duplican gracias a las claves primarias compuestas de las tablas `Set` y a `INSERT IGNORE`).*
3. Revisar la salida generada por las 10 comprobaciones en el fichero **`salida-consola.txt`** ubicado en la raíz del repositorio.

---

## 4. Decisiones y limitaciones

### Respuestas a las decisiones de mapeo

1. **En cada relación muchos a muchos (`Movie–Director`, `Movie–Genre` y `MovieList–Movie`), ¿qué lado es el propietario y por qué lo has elegido así?**
   * En `Movie–Director` y `Movie–Genre`, el lado propietario es **`Movie`** (donde van las anotaciones `@JoinTable` sobre `movies_directors` y `movies_genres`), porque conceptualmente una película es la entidad central cuya ficha gestiona qué directores y géneros tiene asignados (`addDirector`, `addGenre`). En `MovieList–Movie`, el lado propietario es **`MovieList`** (`@JoinTable` sobre `movie_lists_movies`), ya que es la única entidad que conoce la relación (es unidireccional).

2. **¿Por qué `Role` es una clase y no una relación muchos a muchos entre `Actor` y `Movie`?**
   * Porque la tabla `roles` almacena un atributo propio de la asociación: el nombre del personaje interpretado (`role`), además de contar con su propia clave primaria `id`. En JPA, cuando una relación N:M tiene atributos propios, no puede mapearse con `@ManyToMany` y debe promocionarse a una entidad intermedia (`Role`) con dos relaciones `@ManyToOne` hacia `Actor` y `Movie` y una restricción única sobre `(actor_id, movie_id, role)`.

3. **¿Por qué `MovieList` conoce sus películas, pero una película no sabe en qué listas está? ¿Qué ganarías y qué perderías si la relación fuera bidireccional?**
   * Porque el caso de uso funcional consiste en consultar o modificar las películas de una lista concreta, mientras que la ficha de una película no necesita mostrar todas las listas privadas o públicas de los usuarios donde aparece. Si fuera bidireccional ganaríamos poder navegar desde `Movie` a sus listas mediante `movie.getMovieLists()`, pero perderíamos simplicidad en el mantenimiento de ambos lados en memoria, aumentaría el riesgo de ciclos en serialización/`toString` y tendríamos que limpiar manualmente la colección inversa en `Movie` al borrar listas o películas.

4. **¿Qué cascadas has puesto y por qué? ¿Qué ocurre en la comprobación 10 si las quitas?**
   * En `Movie` se ha configurado `cascade = CascadeType.ALL, orphanRemoval = true` en las colecciones `roles` y `comments` (y análogamente en `User` hacia `comments` y `movieLists`), para cumplir la regla de negocio de que al borrar una película se eliminen automáticamente su reparto y sus comentarios asociados. En la comprobación 10, si se quitan esas cascadas, `movieRepository.delete(movieParaBorrar)` falla con una excepción de integridad referencial (`Cannot delete or update a parent row: a foreign key constraint fails`) porque las filas de `roles` y `comments` siguen apuntando al `movie_id` que se intenta eliminar.

5. **¿Cómo has evitado `LazyInitializationException` en la clase de consola?**
   * Combinando dos mecanismos: anotando el método `run` de `ComprobacionConsola` con **`@Transactional`** de Spring (manteniendo abierta la sesión de Hibernate durante toda la ejecución de las pruebas, incluso tras hacer `entityManager.flush()` y `entityManager.clear()`) y utilizando consultas JPQL con **`JOIN FETCH`** en los repositorios (`findByIdWithDirectorsAndGenres`, `findByMovieIdOrderByActorLastName`, `findByActorNameOrderByMovieYear` y `findByUserUsernameAndNameWithMovies`) para cargar las asociaciones necesarias en una sola consulta SQL.

6. **¿Por qué los `id` de `Movie`, `Director`, `Actor` y `Genre` son `Integer`, y los de `User`, `Comment` y `MovieList` pueden ser `Long`?**
   * Porque las tablas `movies`, `directors`, `actors` y `genres` ya existen previamente en `imdb_dwes_entidades.sql` con claves primarias de tipo `INT`; si se mapearan como `Long`, Hibernate generaría columnas `BIGINT` en las claves ajenas de las tablas intermedias y MariaDB rechazaría las restricciones `FOREIGN KEY` por incompatibilidad de tipos. En cambio, `users`, `comments` y `movie_lists` son tablas nuevas creadas íntegramente por Hibernate, por lo que pueden usar `Long` (`BIGINT`) tanto en su `id` como en sus claves ajenas sin conflicto.

### Limitaciones conocidas
* `spring.sql.init.mode` está configurado en `always` para cumplir el arranque en dos fases descrito en el enunciado; las tablas intermedias `movies_directors` y `movies_genres` no duplican filas gracias a su clave primaria compuesta, mientras que `roles` tiene clave autogenerada `id` y restricción única `(actor_id, movie_id, role)`. En un entorno de producción tras la carga inicial debería cambiarse a `never`.

---

## 5. Uso de IA

Se ha utilizado asistencia de IA (Gemini) como apoyo puntual para revisar el mapeo de anotaciones JPA, contrastar las consultas derivadas de Spring Data y estructurar la documentación del proyecto. Todo el código ha sido implementado, ejecutado y verificado sobre la base de datos local MariaDB por el autor de la entrega.