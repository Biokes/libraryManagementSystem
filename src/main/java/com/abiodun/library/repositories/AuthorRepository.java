package com.abiodun.library.repositories;

import com.abiodun.library.models.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByEmailIgnoreCase(String email);
}
