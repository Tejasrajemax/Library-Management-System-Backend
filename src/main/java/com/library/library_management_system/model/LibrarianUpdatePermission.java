package com.library.library_management_system.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "librarian_update_permissions")
public class LibrarianUpdatePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String librarianId;

    private boolean allowName;

    private boolean allowPhone;

    private boolean allowPassword;

    private String status;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibrarianId() {
        return librarianId;
    }

    public void setLibrarianId(String librarianId) {
        this.librarianId = librarianId;
    }

    public boolean isAllowName() {
        return allowName;
    }

    public void setAllowName(boolean allowName) {
        this.allowName = allowName;
    }

    public boolean isAllowPhone() {
        return allowPhone;
    }

    public void setAllowPhone(boolean allowPhone) {
        this.allowPhone = allowPhone;
    }

    public boolean isAllowPassword() {
        return allowPassword;
    }

    public void setAllowPassword(boolean allowPassword) {
        this.allowPassword = allowPassword;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}