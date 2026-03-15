package com.arnab.authentication.Authentication_Application_Backend.Services.auth;

import com.arnab.authentication.Authentication_Application_Backend.DTO.UserDTO;
import com.arnab.authentication.Authentication_Application_Backend.Services.User.UserServiceImplementation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service // so that we can directly autowire it.
@RequiredArgsConstructor
public class AuthServiceImplementation implements AuthService {
    private final UserServiceImplementation userServiceImplementation;
    private final PasswordEncoder passwordEncoder;

    // See, we could have used the same /create user API, but creating a user & registering the user, both are different things. We might have to do some more operations before registering the user.
    @Override
    public UserDTO registerUser(UserDTO userDTO) {
        // Before passing the userDTO, we will change its password to encrypted password
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        return userServiceImplementation.registerUser(userDTO);
    }
}
