package com.ideavault.backend.service;

import com.ideavault.backend.dto.*;

public interface AuthService {
    void register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    void logout(String email);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    UserProfileResponse getProfile(String email);
    void changePassword(String email, PasswordChangeRequest request);
}
