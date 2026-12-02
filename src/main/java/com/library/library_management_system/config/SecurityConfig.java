// SecurityConfig will hold the rules that control access to your Admin and Librarian APIs.

package com.library.library_management_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {
// Bean: Spring to use this security configuration.

    
    @Bean
    // AuthenticationManager is responsible for processing authentication requests in Spring Security.
    // connecting our login system to Spring Security properly
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    // HttpSecurity lets us configure security rules.
    // allows Spring to inject the repository we just created into the security configuration
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository securityContextRepository) throws Exception{

// csrf.disable() temporarily disables CSRF protection so our initial JavaScript login requests can work more simply.
        http.csrf(csrf -> csrf.disable()).securityContext(context -> context.securityContextRepository(securityContextRepository))
                                // authorizeHttpRequests(...) — starts defining which users can access which URLs.
                                        .authorizeHttpRequests(auth -> auth
                            
                            .requestMatchers("/auth/librarian-reset-password").hasRole("PASSWORD_RESET")
                            .requestMatchers("/auth/librarian-unlock-login").permitAll()
            //    /auth/** – Login and logout endpoints are accessible without an existing login.
            //   /librarians/** – Only Admins can access librarian management endpoints.
                            .requestMatchers("/auth/**").permitAll()
                            .requestMatchers("/admin-login.html").permitAll()
                            .requestMatchers("/librarian-login.html").permitAll()
                            .requestMatchers("/", "/index.html").permitAll()
                            .requestMatchers("/admin-dashboard.html").hasRole("ADMIN")
                            .requestMatchers("/librarian-dashboard.html").hasRole("LIBRARIAN")
                            .requestMatchers("/librarian-reset-password.html").hasRole("PASSWORD_RESET")

// Spring Security checks the URLs from top to bottom, and because /librarians/** matches all librarian-related URLs,
// we put the specific /librarians/me rule first so the librarian can access their own profile before the general Admin-only rule is checked.
                            .requestMatchers("/librarians/me").hasRole("LIBRARIAN")
                            .requestMatchers("/librarians/me/permission").hasRole("LIBRARIAN")
                            .requestMatchers("/librarians/**").hasRole("ADMIN")
                            
                        // HttpMethod.GET : to restrict only the GET request that retrieves all transactions.
                            .requestMatchers(HttpMethod.GET, "/book_transactions/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.GET, "/payments/history").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.GET, "/dashboard/**").hasRole("ADMIN")
                            
                        // hasAnyRole() : Allows when we give permission to acess more than one otherwise use "hasRole"
                            .requestMatchers(HttpMethod.GET, "/students/**").hasAnyRole("ADMIN","LIBRARIAN")
                            .requestMatchers(HttpMethod.GET, "/books/**").hasAnyRole("ADMIN","LIBRARIAN")
                            .requestMatchers(HttpMethod.POST, "/books/**").hasAnyRole("ADMIN","LIBRARIAN")
                            .requestMatchers(HttpMethod.DELETE, "/books/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/books/*/quantity").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.POST, "/book_transactions").hasAnyRole("ADMIN","LIBRARIAN")
                            .requestMatchers(HttpMethod.PUT, "/book_transactions/return/**").hasAnyRole("ADMIN","LIBRARIAN")
                            .anyRequest().hasAnyRole("ADMIN","LIBRARIAN"));
        // http.build() creates the security filter chain.
        return http.build();
    }

    @Bean
    public SecurityContextRepository securityContextRepository(){
        // Spring Security to use HTTP sessions to store authenticated users' security information.
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy(){
        return new ChangeSessionIdAuthenticationStrategy();
    }
}
