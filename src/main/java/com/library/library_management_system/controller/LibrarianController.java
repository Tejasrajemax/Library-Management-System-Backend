package com.library.library_management_system.controller;

import com.library.library_management_system.dto.LibrarianLoginUnlockRequest;
import com.library.library_management_system.dto.LibrarianProfileUpdateRequest;
import com.library.library_management_system.model.Librarian;
import com.library.library_management_system.model.LibrarianUpdatePermission;
import com.library.library_management_system.service.AuthService;
import com.library.library_management_system.service.LibrarianLoginUnlockService;
import com.library.library_management_system.service.LibrarianService;
import com.library.library_management_system.service.LibrarianUpdatePermissionService;

import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class LibrarianController {
    private final LibrarianService librarianService;
    private final AuthService authService;
    private final LibrarianUpdatePermissionService permissionService;
    private final LibrarianLoginUnlockService loginUnlockService;

    public LibrarianController(LibrarianService librarianService, AuthService authService, LibrarianUpdatePermissionService permissionService, LibrarianLoginUnlockService loginUnlockService){
        this.librarianService = librarianService;
        this.authService = authService;
        this.permissionService = permissionService;
        this.loginUnlockService = loginUnlockService;
    }

    @PostMapping("/librarians")
    public Map<String, Object> createLibrarian(@RequestBody Map<String, String> request){
        // Verify Password before Create Librarian Id or Add Librarian
        String adminPassword = request.get("adminPassword");
        if(!authService.verifyAdminPassword(adminPassword)){
            throw new RuntimeException("Invalid Admin Passcode");
        }

        Librarian librarian = new Librarian();
        librarian.setName(request.get("name"));
        librarian.setPhone(request.get("phone"));
        librarian.setPassword(request.get("password"));

        Librarian savedLibrarian = librarianService.createLibrarian(librarian);

        return librarianResponse(savedLibrarian);
    }

    // Convert librarian details into a safe response
    private Map<String, Object> librarianResponse(Librarian librarian){
        if(librarian == null){
            return null;
        }
// Used LinkedHashMap to maintain te Insertion Order
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", librarian.getId());
        response.put("librarianId", librarian.getLibrarianId());
        response.put("name", librarian.getName());
        response.put("phone", librarian.getPhone());
        response.put("createdAt", librarian.getCreatedAt());

        return response;
    }
    
    @GetMapping("/librarians")
    public List<Map<String, Object>> getAllLibrarians(){
        List<Librarian> librarians = librarianService.getAllLibrarians();

// response created as Empty list fro safe response
        List<Map<String,Object>> response = new ArrayList<>();

// librarians used here to get all librarian record from database
        for(Librarian librarian : librarians){

// librarianResponse(): to remove all the password while gathering all the librarian records
            response.add(librarianResponse(librarian));
        }
        return response;
    }

    @GetMapping("/librarians/{librarianId}")
    public Map<String, Object> getLibrarianById(@PathVariable String librarianId){
        Librarian librarian = librarianService.getLibrarianById(librarianId);
        return librarianResponse(librarian);
    }

    @PutMapping("/librarians/{librarianId}")
    public Map<String, Object> updateLibrarian( @PathVariable String librarianId,
                                                @RequestBody Map<String, String> request) {

        // Verify Admin passcode
        boolean validAdmin = authService.verifyAdminPassword(request.get("adminPassword"));

        if (!validAdmin) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Admin Passcode");
        }

        // Get updated librarian details
        Librarian librarian = new Librarian();

        librarian.setName(request.get("name"));
        librarian.setPhone(request.get("phone"));
        librarian.setPassword(request.get("password"));

        Librarian updatedLibrarian = librarianService.updateLibrarian(librarianId, librarian);

        if (updatedLibrarian == null) { 
            throw new ResponseStatusException( HttpStatus.NOT_FOUND, "Librarian Not Found" );
        }

        return librarianResponse(updatedLibrarian);
    }

    @DeleteMapping("/librarians/{librarianId}")
    public String deleteLibrarian(@PathVariable String librarianId){
        boolean deleted = librarianService.deleteLibrarian(librarianId);
        if(!deleted){
            return "Librarian Not Found";
        }
        return "Librarian Deleted Successfully";
    }

    @PostMapping("/librarians/{librarianId}/permissions")
    public Map<String, Object> grantLibrarianPermission(
            @PathVariable String librarianId,
            @RequestBody Map<String, Object> request) {

        // Verify Admin passcode
        boolean validAdmin = authService.verifyAdminPassword(
                (String) request.get("adminPassword")
        );

        if (!validAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid Admin Passcode"
            );
        }

        // Create permission
        LibrarianUpdatePermission permission =
                new LibrarianUpdatePermission();

        permission.setLibrarianId(librarianId);
        permission.setAllowName(Boolean.TRUE.equals(request.get("allowName")));
        permission.setAllowPhone(Boolean.TRUE.equals(request.get("allowPhone")));
        permission.setAllowPassword(Boolean.TRUE.equals(request.get("allowPassword")));

        if (!permission.isAllowName()
                && !permission.isAllowPhone()
                && !permission.isAllowPassword()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select at least one permission"
            );
        }

        LibrarianUpdatePermission savedPermission =
                permissionService.grantPermission(permission);

        return Map.of(
                "message", "Permission granted successfully",
                "librarianId", savedPermission.getLibrarianId(),
                "status", savedPermission.getStatus()
        );
    }


    @PostMapping("/librarians/{librarianId}/login-unlock")
    public Map<String, Object> grantLoginUnlock(@PathVariable String librarianId, 
                                                @RequestBody LibrarianLoginUnlockRequest request) {
        // Verify Admin Password
        if(!authService.verifyAdminPassword(request.getAdminPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Admin Passcode");
        }
        
        Librarian librarian = librarianService.getLibrarianById(librarianId);
        if(librarian == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Librarian not Found");
        }

        // Grant 15 min temporary unlock
        var unlock = loginUnlockService.grantUnlock(librarianId);
        
        return Map.of("message", "Login unlock granted Successfully",
                    "librarianId",librarianId,
                    "expiresAt", unlock.getExpiresAt(),
                    "status",unlock.getStatus()
        );
    }
    
// Gets the Librarian ID from the authenticated session.
    @GetMapping("/librarians/me")
    public Map<String, Object> getMyProfile(Authentication authentication){
        String librarianId = authentication.getName();
        Librarian librarian = librarianService.getLibrarianById(librarianId);

        if(librarian == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Librarian Not Found");
        }
        return librarianResponse(librarian);
    }

    @GetMapping("/librarians/me/permission")
    public Map<String, Object> getMyUpdatePermission(Authentication authentication){
        String librarianId = authentication.getName();

        LibrarianUpdatePermission permission = permissionService.getActivePermission(librarianId).orElse(null);

        if(permission == null){
            return Map.of("hasPermission", false);
        }
        return Map.of("hasPermission", true, "allowName", permission.isAllowName(),
                        "allowPhone", permission.isAllowPhone(), "allowPassword", permission.isAllowPassword());
    }
    @PutMapping("/librarians/me")
    public Map<String, String> updateMyProfile(Authentication authentication,
                                        @RequestBody LibrarianProfileUpdateRequest request) {
        String librarianId = authentication.getName();
        
        // Check Whether Admin has granted an Active Permission
        LibrarianUpdatePermission permission = permissionService.getActivePermission(librarianId)
                                                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                                                        "You Do not have Permission to Update your Profile" ));

        // Check Which fields the Librarian is trying to update
        if(request.getName() != null && !permission.isAllowName()){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to update Your Name");
        }

        if(request.getPhone() != null && !permission.isAllowPhone()){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to update Your Phone");
        }

        if(request.getPassword() != null && !permission.isAllowPassword()){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not Allowed to update Your Password");
        }
        
        Librarian updatedLibrarian = librarianService.updateLibrarianProfile(librarianId, request.getName(),
                                                                        request.getPhone(), request.getPassword());

        if(updatedLibrarian == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Librarian not Found");
        }
        permissionService.markPermissionAsUsed(permission);
        return Map.of("message", "Profile updated Successfully");
    }
}