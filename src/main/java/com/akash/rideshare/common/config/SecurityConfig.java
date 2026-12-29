package com.akash.rideshare.common.config;

import com.akash.rideshare.common.security.JwtAuthenticationFilter;
import com.akash.rideshare.common.security.RestAuthenticationEntryPoint;
import com.akash.rideshare.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/health",
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/verify-email",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password",
                                "/api/v1/auth/refresh",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/ws/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/search").permitAll()

                        // Driver Ride Management
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/my-created")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/*/bookings")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/bookings/*/accept")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/bookings/*/reject")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/*/start")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/*/complete")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/*/cancel")
                        .hasRole("DRIVER")

                        // Passenger Ride Search & Seat Bookings
                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/search")
                        .hasAnyRole("PASSENGER", "DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/*/book")
                        .hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/my-bookings")
                        .hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/bookings/*/cancel")
                        .hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/*/driver-location")
                        .hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/rides/*/review")
                        .hasRole("PASSENGER")

                        // Driver Profile, Vehicle & Location
                        .requestMatchers(HttpMethod.POST, "/api/v1/vehicles")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/vehicles/my")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/drivers/*/rating")
                        .hasAnyRole("PASSENGER", "DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/drivers/*/reviews")
                        .hasAnyRole("PASSENGER", "DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/drivers/*/dashboard")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/drivers/location")
                        .hasRole("DRIVER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/drivers/location")
                        .hasRole("DRIVER")

                        // Notifications
                        .requestMatchers(HttpMethod.GET, "/api/v1/notifications")
                        .hasAnyRole("PASSENGER", "DRIVER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/notifications/*/read")
                        .hasAnyRole("PASSENGER", "DRIVER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/notifications/unread-count")
                        .hasAnyRole("PASSENGER", "DRIVER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/drivers/*/profile")
                        .hasAnyRole("PASSENGER", "DRIVER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/*/chat")
                        .hasAnyRole("PASSENGER", "DRIVER")

                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/v1/complaints").hasAnyRole("PASSENGER", "DRIVER")

                        .anyRequest()
                        .authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}