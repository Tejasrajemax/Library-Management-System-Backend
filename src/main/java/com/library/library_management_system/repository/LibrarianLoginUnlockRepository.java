package com.library.library_management_system.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.library.library_management_system.model.LibrarianLoginUnlock;

import jakarta.persistence.LockModeType;

public interface LibrarianLoginUnlockRepository
        extends JpaRepository<LibrarianLoginUnlock, Long> {

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        Optional<LibrarianLoginUnlock> findFirstByLibrarianIdAndStatusOrderByCreatedAtDesc(
                String librarianId,
                String status);
}