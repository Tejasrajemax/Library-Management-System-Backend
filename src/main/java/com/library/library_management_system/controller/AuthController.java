package com.library.library_management_system.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.library.library_management_system.service.AuthService;
import com.library.library_management_system.service.LibrarianLoginUnlockService;
import com.library.library_management_system.service.LibrarianService;
import com.library.library_management_system.dto.LibrarianResetPasswordRequest;
import com.library.library_management_system.dto.LibrarianUnlockLoginRequest;
import com.library.library_management_system.model.Librarian;
import com.library.library_management_system.model.LibrarianLoginUnlock;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final LibrarianLoginUnlockService loginUnlockService;
    private final LibrarianService librarianService;

    public AuthController(AuthService authService, SessionAuthenticationStrategy sessionAuthenticationStrategy, SecurityContextRepository securityContextRepository, LibrarianLoginUnlockService loginUnlockService, LibrarianService librarianService) {
        this.authService = authService;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.loginUnlockService = loginUnlockService;
        this.librarianService = librarianService;
    }

// Frontend sends the Admin ID and password.
// Backend checks the Admin credentials.
// If correct, a session is created and the ADMIN role is saved.
    @PostMapping("/auth/admin-login")

// HttpServletRequest – gives access to the incoming request and its session.
// HttpServletResponse – represents the response sent back to the browser.
    public Map<String, String> adminLogin(@RequestBody Map<String,String> loginData, HttpServletRequest request, HttpServletResponse response) {
        String adminId = loginData.get("adminId");
        String password = loginData.get("password");

    // Verify credentials
        boolean authenticated = authService.authenticateAdmin(adminId, password);

        if(!authenticated){
            return Map.of("message", "Invalid Admin Id or Password");
        }

// UsernamePasswordAuthenticationToken : Spring Security class which represents authentication information about a user (Identity, Credential or Granted Authority).
        // Create Spring Security Authentication
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(adminId, null,
                                                // SimpleGrantedAuthority represents the user's permission or role.
                                                                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        
// SecurityContext as a container that holds information about the currently authenticated user.
        // Create Security Context
        // Empty Container
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();

// the container knows that the authenticated user is the Admin and has the ROLE_ADMIN authority.
        securityContext.setAuthentication(authentication);

// it makes authentication information available to Spring Security during the current request.
        SecurityContextHolder.setContext(securityContext);

        // create Session
        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
        

        // Save Security Context
        securityContextRepository.saveContext(securityContext, request, response);

        return Map.of("message", "Admin Login Successfully");
    }

    @PostMapping("/auth/librarian-login")
    public Map<String, String> librarianLogin(@RequestBody Map<String, String> loginData, HttpServletRequest request, HttpServletResponse response) {
        String librarianId = loginData.get("librarianId");
        String password = loginData.get("password");

        boolean authenticated = authService.authenticateLibrarian(librarianId, password);
        if(!authenticated){
            return Map.of("message", "Invalid Librarian Id or Password");
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(librarianId, null,
                                                            List.of(new SimpleGrantedAuthority("ROLE_LIBRARIAN")));
        
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
        securityContextRepository.saveContext(securityContext, request, response);
    
        return Map.of("message", "Librarian Login Succesfully");
    }

    @PostMapping("/auth/librarian-unlock-login")
    public Map<String, String> librarianUnlockLogin(@RequestBody LibrarianUnlockLoginRequest loginData,
                                                    HttpServletRequest request, HttpServletResponse response) {
        String librarianId = loginData.getLibrarianId();

        // Find and maintain the One time Unlock
        LibrarianLoginUnlock unlock = loginUnlockService.consumeValidUnlock(librarianId)
                                                        .orElseThrow(() -> new ResponseStatusException(
                                                                    HttpStatus.UNAUTHORIZED, "No Valid Login Unlock Found"));

        // Create a Restricted authentication role
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(librarianId, null,
                                                                                List.of(new SimpleGrantedAuthority("ROLE_PASSWORD_RESET")));
        
        // Create a Security Context
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Create session and Save Authentication
        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
        securityContextRepository.saveContext(securityContext, request, response);

        return Map.of("message", "Temporary login Successfully. Please Reset your Password. ");
    }


    @PostMapping("/auth/logout")
    public Map<String, String> logout(HttpSession session) {

    // clears the current request's authentication information.
        SecurityContextHolder.clearContext();

    // destroys the existing login session.
        session.invalidate();

        return Map.of("message", "Logout Successful");
    }

// Password Reset
    @PostMapping("/auth/librarian-reset-password")
    public Map<String, String> resetLibrarianPassword(@RequestBody LibrarianResetPasswordRequest request, HttpSession session) {
        String librarianId = SecurityContextHolder.getContext().getAuthentication()
                                                            .getName();
        String newPassword = request.getNewPassword();

        // Reject an Empty Password
        if(newPassword == null || newPassword.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password can't be Empty");
        }

        // Update Password using existing service Method
        Librarian updatedLibrarian = librarianService.updateLibrarianProfile(librarianId,null,null,newPassword);
        if(updatedLibrarian == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Librarian not Found");
        }

        // End the Restricted Session after Password reset
        SecurityContextHolder.clearContext();
        session.invalidate();

        return Map.of("message", "Password reset Successfully. Please log in using your new Password");
    }
    
}
