package com.arnab.authentication.Authentication_Application_Backend.Services.User;

import com.arnab.authentication.Authentication_Application_Backend.DTO.UserDTO;

import java.util.Optional;

// For loose coupling we will make interface. And services are the place where we will write business logic. So even if the structure of the methods got changed, the name will remain the same.
public interface UserService {
    public UserDTO registerUser(UserDTO userDTO);

    public UserDTO getUserByEmail(String email);

    public Optional<UserDTO> getUserById(Long userId);

    public UserDTO updateUser(UserDTO userDTO, Long userId);

    // if the user is deleted then we will return true else false
    public boolean deleteUser(Long userId);

    public Iterable<UserDTO> getAllUsers();
}
