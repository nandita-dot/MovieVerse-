package com.nihilum.movieVerse.repository;

import com.nihilum.movieVerse.model.Movie;
import com.nihilum.movieVerse.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowRepository extends JpaRepository<Show, Long> {
}
