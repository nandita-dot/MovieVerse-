# 🎬 MovieVerse

A scalable movie ticket booking backend built with **Java, Spring Boot, Spring Data JPA, and MySQL**.

MovieVerse is being developed as a production-oriented backend rather than a simple CRUD application. The project focuses on clean layered architecture, relational database design, transactional booking, and concurrency-safe seat reservation.

> 🚧 **Project Status:** Active Development

---

## 📌 Overview

MovieVerse is a movie ticket booking system where users can:

- Browse movies
- View theatres
- View available shows
- View seats for a particular show
- Book multiple seats
- View their bookings
- Cancel bookings

The primary engineering challenge of the project is ensuring that **two users cannot successfully book the same seat for the same show**, even when booking requests arrive concurrently.


##🏗️ Architecture

MovieVerse follows a layered backend architecture:

  [![Architecture diagram of nandita-dot/movieverse-](https://gitdiagram.com/nandita-dot/movieverse-/diagram.png)](https://gitdiagram.com/nandita-dot/movieverse-?utm_source=readme&utm_medium=picture)

  Logical ER Diagram:

    User (1) ───────────────< (N) Booking (N) >─────────────── (1) Show
                                   ▲                              ▲ │
                                   │ (1)                          │ │ (N)
                                   │                              │ ▼
                                  (N)                             │ Movie (1)
                              BookingSeat ────────────────────────┘
                                  (N)                     (1)
                                   │
                                   ▼ (1)
                                 Seat (N) >─────────────── (1) Theatre (1) <─── (N) Show
