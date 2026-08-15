package com.nihilum.movieVerse.repository;

import com.nihilum.movieVerse.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
}
