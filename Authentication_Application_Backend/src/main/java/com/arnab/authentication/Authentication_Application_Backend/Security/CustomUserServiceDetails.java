package com.arnab.authentication.Authentication_Application_Backend.Security;

import com.arnab.authentication.Authentication_Application_Backend.Entities.User;
import com.arnab.authentication.Authentication_Application_Backend.Exception.ResourceNotFoundException;
import com.arnab.authentication.Authentication_Application_Backend.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


// Now this will be our userDetails class. So all the user will be not fetched from the DB
@Service
@RequiredArgsConstructor
public class CustomUserServiceDetails implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // here username is nothing but our email.
        User user = userRepository.findByEmail(username).orElseThrow(() -> new BadCredentialsException(("Invalid email or password")));

        return user;
    }
}
