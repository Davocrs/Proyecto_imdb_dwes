# Proyecto `imdb_dwes` — Entrega UT3

Aplicación web de **Desarrollo Web en Entorno Servidor (DWES)**, 2.º DAW, con **Java 21**, **Spring Boot**, **Spring Data JPA**, **Thymeleaf** y **MariaDB**. Muestra un catálogo de películas de solo lectura (portada, fichas de película, actor y director, y listas) sobre el modelo común de la entrega 2.

---

## Cómo arrancar

Requisitos: JDK 21, Maven (o el wrapper `./mvnw`) y MariaDB en `localhost:3306`.

1. **Base de datos recién creada:** ejecutar `imdb_dwes_entidades.sql` en MariaDB (crea `imdb_dwes` y carga actores, directores, géneros y películas).
2. **Credenciales:** revisar `spring.datasource.username` y `spring.datasource.password` en `src/main/resources/application.properties`.
3. **Primer arranque:** `./mvnw spring-boot:run` (o ejecutar `ProyectoImdbDwesApplication` desde IntelliJ). Hibernate (`ddl-auto=update`) crea las tablas restantes (`roles`, `users`, `comments`, `movie_lists`, y las intermedias).
4. **Datos de prueba:** parar la aplicación y ejecutar `imdb_dwes_pruebas.sql` en MariaDB (usuarios, comentarios y listas).
5. Volver a arrancar y abrir `http://localhost:8080`.

El modelo común (paquete `model`) y los scripts SQL no se modifican.

---

## Qué hace

Solo hay peticiones `GET`; nada modifica datos.

| Página | Ruta |
|---|---|
| Portada: películas con cartel, título, año y nota | `/` |
| Ficha de película: géneros, directores, reparto con su papel y comentarios (el más reciente primero, con marca «editado») | `/movies/{id}` |
| Ficha de actor: sus películas por año | `/actors/{id}` |
| Ficha de director: sus películas por año | `/directors/{id}` |
| Lista: nombre, descripción, dueño y películas | `/lists/{id}` |

Un id inexistente devuelve la página `error/404`, y un id con formato no válido, `error/400` (plantillas en `templates/error/`).

Estructura: `controller` (peticiones y nombre de la vista) → `service` (lógica, transacciones de solo lectura, conversión a DTO) → `repository` (consultas Spring Data) → `model` (entidades). Los controladores y las plantillas solo reciben objetos del paquete `dto`.

---

## Cómo se prueba

Con la base de datos cargada y la aplicación en marcha:

| # | Comprobación | Resultado |
|---|---|---|
| 1 | `/` muestra las películas con cartel, título, año y nota, enlazadas a su ficha | _pendiente de anotar_ |
| 2 | `/movies/207992` muestra géneros, directores, reparto y comentarios | _pendiente de anotar_ |
| 3 | Una película sin nota muestra «Sin nota»; un comentario modificado muestra «editado» | _pendiente de anotar_ |
| 4 | `/actors/22591` muestra su filmografía enlazada | _pendiente de anotar_ |
| 5 | `/directors/78273` muestra sus películas enlazadas | _pendiente de anotar_ |
| 6 | `/lists/1` muestra nombre, descripción, dueño y películas | _pendiente de anotar_ |
| 7 | `/movies/9999` y `/ruta-inexistente` devuelven 404; `/movies/abc` devuelve 400 | _pendiente de anotar_ |

---

## Decisiones

### 1. El viaje de `GET /movies/9999` hasta el 404
La petición llega a `MovieController.movieDetail`, que llama a `MovieService.findDetailById(9999)`. El servicio pide la película al repositorio (`findDetailById`), que devuelve un `Optional` vacío. El controlador lo convierte en una `ResponseStatusException` con estado 404. Spring Boot la traduce a la respuesta de error y busca la plantilla `templates/error/404.html`, que se muestra con los fragmentos comunes y sin trazas.

### 2. DTO en lugar de entidades en el controlador
Las entidades tienen relaciones `LAZY` que solo se pueden leer dentro de la transacción del servicio. Un DTO es una copia plana con exactamente lo que necesita la vista, así que la plantilla no puede disparar consultas ni fallar con `LazyInitializationException`. Además, el controlador y las plantillas no dependen del modelo de base de datos: si una entidad cambia, solo se toca la conversión en el servicio.

### 3. Dónde se leen el reparto y los comentarios
Se leen dentro de `MovieService.findDetailById`, que es `@Transactional(readOnly = true)`. La consulta `MovieRepository.findDetailById` trae con `JOIN FETCH` los directores, géneros, reparto (con su actor) y comentarios (con su autor), y el servicio los convierte a `CastMemberDto` y `CommentDto`. Con `spring.jpa.open-in-view=false` no hay sesión abierta en la vista, por lo que todo debe estar cargado antes de salir del servicio.

### 4. Interfaz, implementación e inyección por constructor
Los servicios reciben sus repositorios por el constructor (campos `final`), lo que deja claras sus dependencias y facilita probarlos con un repositorio simulado. **Limitación actual:** los servicios son clases concretas; no he separado todavía interfaz e implementación (`MovieService` / `MovieServiceImpl`).

### 5. El comentario con `<b>`: `th:text` frente a `th:utext`
`th:text` escapa el HTML: un comentario con `<b>hola</b>` se muestra literalmente como texto. `th:utext` lo interpretaría y mostraría «hola» en negrita, lo que permite inyectar HTML o scripts (XSS) escritos por los usuarios. Por eso el texto de los comentarios usa `th:text`.

### 6. Mis fragmentos y cómo añadir un enlace al menú
En `templates/fragmentos.html` hay tres: `cabeza(titulo)` (metadatos, título de la pestaña como parámetro y hoja de estilos), `cabecera` (navegación) y `pie`. Todas las páginas los incluyen con `th:replace`. Para añadir un enlace al menú se edita solo `cabecera` (por ejemplo, un `<a th:href="@{/ruta}">` dentro de `<nav>`) y aparece en todas las páginas.

### Decisiones de mapeo heredadas
- `Movie–Director` y `Movie–Genre`: lado propietario `Movie` (`@JoinTable`). `MovieList–Movie`: lado propietario `MovieList`, unidireccional.
- `Role` es una entidad intermedia (actor, película y papel) con restricción única `(actor_id, movie_id, role)`.
- `id` de `Movie`, `Director`, `Actor` y `Genre` son `Integer` (las tablas base usan `INT`); `users`, `comments` y `movie_lists` usan `Long`.

### Limitaciones conocidas
- Las 10 mejores películas se recortan en la plantilla; el servicio devuelve todas ordenadas.
- Algunas ordenaciones (reparto, comentarios, filmografías) se hacen en Java en el servicio.
- No hay `@ControllerAdvice` ni excepción propia; el 404 y el 400 los gestiona Spring Boot con las plantillas de `error/`.

---

## Uso de IA

He usado asistencia de IA para redactar este `README.md`. El resto del código es mío.

---

## Git

Commits con Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`), con el `refactor:` del modelo común separado del resto. Entrega marcada con la etiqueta anotada `entrega-ut3`.
