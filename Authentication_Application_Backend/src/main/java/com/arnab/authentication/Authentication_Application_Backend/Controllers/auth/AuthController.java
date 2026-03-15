package com.arnab.authentication.Authentication_Application_Backend.Controllers.auth;

import com.arnab.authentication.Authentication_Application_Backend.DTO.LoginRequest;
import com.arnab.authentication.Authentication_Application_Backend.DTO.TokenResponse;
import com.arnab.authentication.Authentication_Application_Backend.DTO.UserDTO;
import com.arnab.authentication.Authentication_Application_Backend.Entities.User;
import com.arnab.authentication.Authentication_Application_Backend.Exception.ResourceNotFoundException;
import com.arnab.authentication.Authentication_Application_Backend.Repositories.UserRepository;
import com.arnab.authentication.Authentication_Application_Backend.Services.auth.AuthServiceImplementation;
import com.arnab.authentication.Authentication_Application_Backend.Services.auth.JWTService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AuthServiceImplementation authServiceImplementation;
    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final ModelMapper modelMapper;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> loginUser(@RequestBody LoginRequest loginRequest) {
        // First authenticate the user
        Authentication authentication = authenticateUser(loginRequest);

        // find the user with given email & password
        User user = userRepository.findByEmail(loginRequest.email()).orElseThrow(() -> new ResourceNotFoundException("No user found with given email"));

        if (!user.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }

        // Generate the token
        String token = jwtService.generateToke(user);

        TokenResponse response =  TokenResponse.of(token, "", jwtService.getAccessTokenExpirationTimeInSeconds(), modelMapper.map(user, UserDTO.class));

        return ResponseEntity.ok(response);
    }

    private Authentication authenticateUser(LoginRequest loginRequest) {
        // First we need authentication manager
        return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password()));
    }

    @PostMapping("/register")
    public ResponseEntity<UserDTO> registerUser(@RequestBody UserDTO userDTO) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authServiceImplementation.registerUser(userDTO));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
