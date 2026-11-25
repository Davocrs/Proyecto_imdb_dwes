# Proyecto IMDb DWES — Entrega 1 (Modelo de Datos y Repositorios JPA)

Aplicación Spring Boot desarrollada para la **UT3 de Desarrollo Web en Entorno Servidor (DWES)** que implementa el modelo de dominio relacional de **IMDb (`imdb_dwes`)** mediante Spring Data JPA / Hibernate sobre MariaDB, junto con una batería de comprobaciones automatizadas por consola (`CommandLineRunner`).

---

## 1. Tecnologías utilizadas

* **Java 21** y **Spring Boot 3.x**
* **Spring Data JPA / Hibernate** (mapeo objeto-relacional y consultas JPQL con `JOIN FETCH`)
* **MariaDB** (`imdb_dwes`)
* **Maven** (gestión de dependencias y construcción)

---

## 2. Estructura del proyecto

```text
src/main/java/com/credencia/imdb/
├── model/
│   ├── Actor.java          # Entidad actors (1:N con Role, enumerado Gender)
│   ├── Director.java       # Entidad directors (N:M con Movie)
│   ├── Gender.java         # Enumerado M / F
│   ├── Genre.java          # Entidad genres (N:M con Movie)
│   ├── Movie.java          # Entidad movies (propietaria de N:M con Director y Genre, 1:N con Role)
│   └── Role.java           # Entidad intermedia con atributo propio 'role' (N:1 con Movie y Actor)
├── repository/
│   ├── ActorRepository.java
│   ├── DirectorRepository.java
│   ├── GenreRepository.java
│   ├── MovieRepository.java
│   └── RoleRepository.java
├── ComprobacionConsola.java                     # CommandLineRunner con 10 pruebas de lectura y CRUD
└── ProyectoImdbDwesEntrega1Application.java     # Clase principal de arranque