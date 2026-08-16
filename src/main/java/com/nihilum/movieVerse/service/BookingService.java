package com.nihilum.movieVerse.service;

import com.nihilum.movieVerse.dto.BookingRequest;
import com.nihilum.movieVerse.model.*;
import com.nihilum.movieVerse.repository.BookingRepository;
import com.nihilum.movieVerse.repository.BookingSeatRepository;
import com.nihilum.movieVerse.repository.SeatRepository;
import com.nihilum.movieVerse.repository.ShowRepository;
import com.nihilum.movieVerse.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final UserRepository userRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;

    public BookingService(
            UserRepository userRepository,
            ShowRepository showRepository,
            SeatRepository seatRepository,
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository) {

        this.userRepository = userRepository;
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
    }

//    public BookingService(BookingRepository bookingRepository) {
//        this.bookingRepository = bookingRepository;
//    }

    public Booking createBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {

        // 1. Find user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // 2. Find show
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() ->
                        new RuntimeException("Show not found"));

        List<Long> seatIds = request.getSeatIds();

        // 3. Validate duplicate seats
        if (seatIds.size() !=
                seatIds.stream().distinct().count()) {

            throw new RuntimeException(
                    "Duplicate seat IDs in request");
        }

        // 4. Find seats
        List<Seat> seats =
                seatRepository.findAllById(seatIds);

        if (seats.size() != seatIds.size()) {
            throw new RuntimeException(
                    "One or more seats do not exist");
        }

        // 5. Validate theatre
        for (Seat seat : seats) {

            if (!seat.getTheatre().getId()
                    .equals(show.getTheatre().getId())) {

                throw new RuntimeException(
                        "Seat " + seat.getSeatNumber()
                                + " does not belong to this theatre");
            }
        }

        // 6. Check availability
        for (Seat seat : seats) {

            if (bookingSeatRepository
                    .existsByShowIdAndSeatId(
                            show.getId(),
                            seat.getId())) {

                throw new RuntimeException(
                        "Seat " + seat.getSeatNumber()
                                + " is already booked");
            }
        }

        // 7. Create booking
        Booking booking = new Booking();

        booking.setUser(user);
        booking.setShow(show);
        booking.setTotalAmount(
                show.getPrice() * seats.size());
        booking.setStatus("CONFIRMED");
        booking.setCreatedAt(LocalDateTime.now());

        booking = bookingRepository.save(booking);

        // 8. Create booking-seat records
        for (Seat seat : seats) {

            BookingSeat bookingSeat =
                    new BookingSeat();

            bookingSeat.setBooking(booking);
            bookingSeat.setShow(show);
            bookingSeat.setSeat(seat);
            bookingSeat.setPrice(show.getPrice());

            bookingSeatRepository.save(bookingSeat);
        }

        return booking;
    }
}