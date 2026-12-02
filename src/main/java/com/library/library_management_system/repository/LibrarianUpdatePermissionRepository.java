package com.library.library_management_system.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.library.library_management_system.model.LibrarianUpdatePermission;

public interface LibrarianUpdatePermissionRepository
        extends JpaRepository<LibrarianUpdatePermission, Long> {

Optional<LibrarianUpdatePermission>
        findFirstByLibrarianIdAndStatusOrderByCreatedAtDesc(
                String librarianId,
                String status
        );
}