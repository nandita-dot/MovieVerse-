package com.nihilum.movieVerse.repository;

import com.nihilum.movieVerse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
