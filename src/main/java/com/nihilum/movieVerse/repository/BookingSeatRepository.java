package com.nihilum.movieVerse.repository;

import com.nihilum.movieVerse.model.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingSeatRepository extends JpaRepository<BookingSeat, Long> {
    boolean existsByShowIdAndSeatId(Long showId, Long seatId);

    List<BookingSeat> findByShowIdAndSeatIdIn(
            Long showId,
            List<Long> seatIds
    );
}
