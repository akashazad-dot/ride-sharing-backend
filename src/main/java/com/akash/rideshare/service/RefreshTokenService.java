package com.akash.rideshare.service;

import com.akash.rideshare.entity.RefreshToken;
import com.akash.rideshare.user.entity.User;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user);

    RefreshToken verifyExpiration(RefreshToken token);

    RefreshToken findByToken(String token);

    void deleteByUser(User user);

}
