package com.akash.rideshare.common.config;
import com.akash.rideshare.common.security.JwtAuthenticationFilter;

import com.akash.rideshare.common.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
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
                                "/ws/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/book")
                        .hasRole("PASSENGER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/rides/available")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/*/accept")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/*/start")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/*/complete")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/*/cancel")
                        .hasAnyRole("PASSENGER","DRIVER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/rides/my")
                        .hasRole("PASSENGER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/rides/my-assigned")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/*/review")
                        .hasRole("PASSENGER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/drivers/*/rating")
                        .hasAnyRole("PASSENGER","DRIVER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/drivers/*/reviews")
                        .hasAnyRole("PASSENGER","DRIVER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/drivers/*/dashboard")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/rides/*/arrive")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/vehicles")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/vehicles/my")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.PUT,"/api/v1/drivers/location")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.GET,"/api/v1/drivers/location")
                        .hasRole("DRIVER")

                        .requestMatchers(HttpMethod.GET, "/api/v1/rides/*/driver-location")
                        .hasRole("PASSENGER")

                        .requestMatchers(HttpMethod.POST,"/api/v1/notifications/*/read")
                        .hasAnyRole("PASSENGER","DRIVER","ADMIN")

                        .requestMatchers(HttpMethod.GET,"/api/v1/notifications/unread-count")
                        .hasAnyRole("PASSENGER","DRIVER","ADMIN")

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
