package com.akash.rideshare.common.config;

import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.enums.Role;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ADMIN_EMAIL ="admin@rideshare.com";

    @Override
    public void run(String... args) {
        if(userRepository.findByEmail(ADMIN_EMAIL).isEmpty()){
            User admin = new User();
            admin.setFullName("System_Admin");
            admin.setEmail(ADMIN_EMAIL);
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setPhoneNumber("9999999999");
            admin.setRole(Role.ADMIN);
            admin.setOnline(false);
            admin.setCreatedDate(LocalDateTime.now());
            admin.setUpdatedDate(LocalDateTime.now());

            userRepository.save(admin);
            System.out.println(">>> Default ADMIN user seeded: \" + ADMIN_EMAIL + \" / Admin@123");
        }
    }

}
