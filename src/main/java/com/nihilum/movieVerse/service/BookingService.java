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
        //1. Create User
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // 2. Find show
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() ->
                        new RuntimeException("Show not found"));

        // 3. Validate seat selection
        List<Long> seatIds = request.getSeatIds();

        if (seatIds == null || seatIds.isEmpty()) {
            throw new RuntimeException("No seats selected");
        }

        // 4. Check availability
        for (Long seatId : seatIds) {
            if (bookingSeatRepository
                    .existsByShowIdAndSeatId(
                            show.getId(),
                            seatId)) {

                throw new RuntimeException(
                        "Seat " + seatId + " is already booked"
                );
            }
        }

        // 5. Create booking
        Booking booking = new Booking();

        booking.setUser(user);
        booking.setShow(show);
        booking.setStatus("CONFIRMED");
        booking.setCreatedAt(LocalDateTime.now());

        double totalAmount =
                show.getPrice() * seatIds.size();

        booking.setTotalAmount(totalAmount);

        booking = bookingRepository.save(booking);

        // 6. Create BookingSeat records
        for (Long seatId : seatIds) {

            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Seat not found"));

            BookingSeat bookingSeat = new BookingSeat();

            bookingSeat.setBooking(booking);
            bookingSeat.setShow(show);
            bookingSeat.setSeat(seat);
            bookingSeat.setPrice(show.getPrice());

            bookingSeatRepository.save(bookingSeat);
        }

        // 7. Return booking
        return booking;
    }
}