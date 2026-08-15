package com.nihilum.movieVerse.repository;

import com.nihilum.movieVerse.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Long> {
}
