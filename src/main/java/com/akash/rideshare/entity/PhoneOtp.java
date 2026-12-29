package com.akash.rideshare.entity;


import com.akash.rideshare.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name ="phone_otps")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhoneOtp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false,length = 15)
    private String phoneNumber;

    @Column(nullable = false,length = 6)
    private String otpCode;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean used=false;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
