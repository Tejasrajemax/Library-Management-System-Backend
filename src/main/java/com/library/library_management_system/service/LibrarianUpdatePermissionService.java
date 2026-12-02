package com.library.library_management_system.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.library.library_management_system.model.LibrarianUpdatePermission;
import com.library.library_management_system.repository.LibrarianUpdatePermissionRepository;

@Service
public class LibrarianUpdatePermissionService {

    private final LibrarianUpdatePermissionRepository permissionRepository;

    public LibrarianUpdatePermissionService(
            LibrarianUpdatePermissionRepository permissionRepository) {

        this.permissionRepository = permissionRepository;
    }

    public LibrarianUpdatePermission grantPermission(LibrarianUpdatePermission permission) 
    {

        Optional<LibrarianUpdatePermission> existingPermission =
                permissionRepository
                        .findFirstByLibrarianIdAndStatusOrderByCreatedAtDesc(
                                permission.getLibrarianId(), "ACTIVE");

        if (existingPermission.isPresent()) {
            throw new IllegalStateException(
                    "This librarian already has an active permission.");
        }

        return permissionRepository.save(permission);
    }

    public Optional<LibrarianUpdatePermission> getActivePermission(
            String librarianId) {

        return permissionRepository
                .findFirstByLibrarianIdAndStatusOrderByCreatedAtDesc(
                        librarianId, "ACTIVE");
    }

    public void markPermissionAsUsed(
            LibrarianUpdatePermission permission) {

        permission.setStatus("USED");
        permissionRepository.save(permission);
    }
}