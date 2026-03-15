package com.arnab.authentication.Authentication_Application_Backend.Services.auth;

import com.arnab.authentication.Authentication_Application_Backend.DTO.UserDTO;

public interface AuthService {
    // Register User
    UserDTO registerUser(UserDTO userDTO);
}
