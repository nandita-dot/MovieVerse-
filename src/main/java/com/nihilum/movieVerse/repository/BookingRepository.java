package com.nihilum.movieVerse.repository;

import com.nihilum.movieVerse.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
