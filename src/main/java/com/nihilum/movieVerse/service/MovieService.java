package com.nihilum.movieVerse.service;

import com.nihilum.movieVerse.model.Movie;
import com.nihilum.movieVerse.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }
    public Movie createMovie(Movie movie) {
        return movieRepository.save(movie);
    }
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
    public Movie getMovieById(Long id) {
        return movieRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie with id: " + id + " not found"));
    }
    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }
}
