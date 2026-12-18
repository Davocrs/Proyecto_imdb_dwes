# Proyecto `imdb_dwes` — Entrega UT3

Aplicación web desarrollada para **Desarrollo Web en Entorno Servidor (DWES)** (2.º DAW) sobre **Java 21**, **Spring Boot 4.2.0**, **Spring Data JPA / Hibernate**, **Thymeleaf** y **MariaDB**. En esta entrega se expone el catálogo web en `http://localhost:8080` (limitado en portada a las 10 mejores películas por valoración) y la ficha detallada de cada película con dirección, géneros, reparto y comentarios, manteniendo el modelo relacional y las pruebas de consola heredadas de la UT2.

---

## 1. Cómo arrancar

### Requisitos previos
- **JDK 21**
- **Maven** (o el wrapper incluido `./mvnw` / `mvnw.cmd`)
- **MariaDB** en ejecución en `localhost:3306`

### Pasos de puesta en marcha
1. **Crear la base de datos y las tablas base:** ejecutar íntegro el script `imdb_dwes_entidades.sql` en MariaDB (crea/reinicia `imdb_dwes` y carga `actors`, `directors`, `genres` y `movies`). No mantener este script dentro de `src/main/resources/` si incluye `DROP DATABASE IF EXISTS imdb_dwes;`.
2. **Configurar credenciales en `src/main/resources/application.properties`:** ajustar URL JDBC, `spring.datasource.username` y `spring.datasource.password`, y comprobar que `imdb_dwes_relaciones.sql` está disponible si se usa inicialización SQL.
3. **Arrancar la aplicación:** ejecutar `org.davidce.imdb.ProyectoImdbDwesApplication` desde IntelliJ IDEA o mediante Maven (`./mvnw spring-boot:run`).
   - Hibernate (`spring.jpa.hibernate.ddl-auto=update`) crea o actualiza las tablas de relaciones y soporte (`movies_directors`, `movies_genres`, `roles`, `users`, `comments`, `movie_lists`, `movie_lists_movies`).
   - Se cargan las relaciones iniciales desde `imdb_dwes_relaciones.sql` (si está habilitado `spring.sql.init.*`).
4. **Verificar en navegador:** abrir `http://localhost:8080` para revisar el top 10 en portada y entrar en la ficha de una película (por ejemplo, *Star Wars*) para comprobar géneros, dirección, reparto, carátulas y comentarios.

---

## 2. Qué hace

- **Modelo JPA (`org.davidce.imdb.model`):** mapea las 8 entidades del dominio (`Movie`, `Director`, `Actor`, `Genre`, `Role`, `User`, `Comment`, `MovieList`) y los enumerados `Gender` (`M`, `F`) y `UserRole` (`USER`, `ADMIN`) con sus restricciones de unicidad, longitudes, nulabilidad e integridad referencial.
- **Repositorios Spring Data JPA (`org.davidce.imdb.repository`):** repositorios por entidad con consultas derivadas y JPQL con `JOIN FETCH`.
- **Interfaz web (Spring MVC + Thymeleaf):** portada con las 10 mejores películas (`findTop10ByOrderByRatingDesc` o límite equivalente) y vista de detalle con metadatos, reparto y comentarios.
- **Comprobación por consola (`org.davidce.imdb.app.ComprobacionConsola`):** `CommandLineRunner` de referencia de la fase anterior (`salida-consola.txt` en la raíz del repositorio).

---

## 3. Cómo se prueba

1. Cargar `imdb_dwes_entidades.sql` en MariaDB y arrancar `ProyectoImdbDwesApplication`.
2. Comprobar en MariaDB el recuento de tablas de relaciones.
3. Verificar en `http://localhost:8080` que se muestran las 10 mejores películas, sus carátulas, el detalle de película y los comentarios de prueba (asegurando que existan registros en `users` y `comments` si no vienen precargados).

---

## 4. Decisiones y limitaciones

### Decisiones de mapeo

- **Lado propietario en relaciones muchos a muchos:** en `Movie–Director` y `Movie–Genre`, el lado propietario es **`Movie`** (`@JoinTable` sobre `movies_directors` y `movies_genres`), porque la película gestiona sus directores y géneros. En `MovieList–Movie`, el lado propietario es **`MovieList`** (`@JoinTable` sobre `movie_lists_movies`), al ser una relación unidireccional.
- **Entidad intermedia `Role`:** `roles` tiene un atributo propio (`role`, el personaje o papel interpretado) y clave propia, por lo que se modela como una entidad intermedia con dos relaciones `@ManyToOne` hacia `Actor` y `Movie` y una restricción única sobre `(actor_id, movie_id, role)`.
- **Unidireccionalidad en `MovieList`:** solo `MovieList` conoce sus películas para mantener simple el mantenimiento en memoria, evitar ciclos en `toString` o serialización y no cargar listas innecesarias al consultar la ficha de una película.
- **Cascadas en el borrado:** en `Movie` se configuran cascadas (`CascadeType.ALL`) y `orphanRemoval = true` en `roles` y `comments` (y en `User` hacia `comments` y `movieLists`) para que el borrado de una película no deje registros huérfanos ni falle por clave foránea.
- **Prevención de `LazyInitializationException`:** se combinan contextos transaccionales (`@Transactional`) donde corresponde y consultas `JOIN FETCH` en los repositorios para cargar las colecciones necesarias.
- **Tipos de identificadores:** los `id` de `Movie`, `Director`, `Actor` y `Genre` son `Integer` porque las tablas base del script SQL usan `INT` y cambiarlos a `BIGINT` rompería la compatibilidad de claves foráneas con las tablas intermedias. Las tablas nuevas creadas por Hibernate (`users`, `comments` y `movie_lists`) usan `Long` (`BIGINT`).

### Limitaciones conocidas
- Si `spring.sql.init.mode` está en `always`, conviene revisarlo antes de pasar a producción o de hacer pruebas destructivas para no reinyectar scripts en cada arranque.
- Los datos de `users` y `comments` de prueba deben mantenerse coherentes con los `id` existentes en `movies`.

---

## 5. Git, entrega y uso de IA

- **Historial y etiqueta:** commits con formato Conventional Commits (`feat:`, `fix:`, `docs:`, `chore:`) y etiqueta `entrega-ut3` creada con create new tag y subida con `git push origin entrega-ut3`.
- **Uso de IA:** se ha utilizado asistencia de IA para el **`README.md`**.
