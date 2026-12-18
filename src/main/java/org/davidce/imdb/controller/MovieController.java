package org.davidce.imdb.controller;

import org.davidce.imdb.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping({"/", "/movies"})
    public String listMovies(Model model) {
        model.addAttribute("movies", movieService.findAllOrdered());
        return "index";
    }

    @GetMapping("/movies/{id}")
    public String movieDetail(@PathVariable Integer id, Model model) {
        var movie = movieService.findDetailById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Película no encontrada"));
        model.addAttribute("movie", movie);
        return "movies/detail";
    }
}