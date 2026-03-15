package com.arnab.authentication.Authentication_Application_Backend.Services.User;

import com.arnab.authentication.Authentication_Application_Backend.DTO.UserDTO;
import com.arnab.authentication.Authentication_Application_Backend.Entities.User;
import com.arnab.authentication.Authentication_Application_Backend.Enums.Provider;
import com.arnab.authentication.Authentication_Application_Backend.Exception.ResourceNotFoundException;
import com.arnab.authentication.Authentication_Application_Backend.Repositories.UserRepository;
import com.arnab.authentication.Authentication_Application_Backend.Utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImplementation implements UserService {
    // Since we have used required args constructor, so automatically a constructor will be created & this object will be injected.
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional // to make it as a single transaction. If anything fails user will not be created.
    public UserDTO registerUser(UserDTO userDTO) {
        // Email, name, password should not be null
        if (StringUtils.isNullOrEmpty(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email is required");
        }

        if (StringUtils.isNullOrEmpty(userDTO.getPassword())) {
            throw new IllegalArgumentException("Password is required");
        }

        if (StringUtils.isNullOrEmpty(userDTO.getName())) {
            throw new IllegalArgumentException("Name is required");
        }

        if (userRepository.findByEmail(userDTO.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        /*

            All our validations are done. Now it's time to save the user into our db. But we cannot directly pass UserDTO to userRepository because it expects UserRepository. So now we have to convert UserDTO to User entity. Either we can make one method and do it manually else we can use a library called ModelMapper

            We are not making an object of modelMapper by using "new" keyword because in ProjectConfig file we have already created its bean.

        */
        User user = modelMapper.map(userDTO, User.class);

        if (user.getProvider() == null) {
            user.setProvider(Provider.LOCAL);
        }

        User savedUser = userRepository.save(user);

        return modelMapper.map(savedUser, UserDTO.class);
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        if (StringUtils.isNullOrEmpty(email)) {
            throw new IllegalArgumentException("Email is required");
        }

        Optional<User> user = userRepository.findByEmail(email);

        if (user.isPresent()) {
            User temp = user.get();
            return modelMapper.map(temp, UserDTO.class);
        }
        else {
            throw new ResourceNotFoundException("User with given email doesnot exist");
        }
    }

    @Override
    public Optional<UserDTO> getUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User Id is required");
        }

        Optional<User> user = userRepository.findById(userId);

        if (user.isPresent()) {
            return Optional.of(modelMapper.map(user.get(), UserDTO.class));
        }
        else {
            return null;
        }
    }

    @Override
    public UserDTO updateUser(UserDTO userDTO, Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User Id is required");
        }

        Optional<User> user = userRepository.findById(userId);

        if (user.isPresent()) {
            User userTobeUpdated = user.get();

            // Only name, email, photo, password needs to be updated.

            if (!StringUtils.isNullOrEmpty(userDTO.getName())) {
                userTobeUpdated.setName(userDTO.getName());
            }

            if (!StringUtils.isNullOrEmpty(userDTO.getEmail())) {
                /*

                    Check if the new email is already registered or not. But lets say user gave the same email again, like didn't made any changes, then at that time we should not resist the user from updating it. So we will make one extra check weather the email is same or not

                */
                if (!userDTO.getEmail().equals(userTobeUpdated.getEmail()) && userRepository.findByEmail(userDTO.getEmail()).isPresent()) {
                    throw new IllegalArgumentException("Email already exists");
                }

                userTobeUpdated.setEmail(userDTO.getEmail());
            }

            if (!StringUtils.isNullOrEmpty(userDTO.getPassword())) {
                userTobeUpdated.setPassword(userDTO.getPassword());
            }

            if (!StringUtils.isNullOrEmpty(userDTO.getPhoto())) {
                userTobeUpdated.setPhoto(userDTO.getPhoto());
            }

            User newUpdatedUser = userRepository.save(userTobeUpdated);
            return modelMapper.map(newUpdatedUser, UserDTO.class);
        }
        else {
            throw new ResourceNotFoundException("User with given id doesnot exist");
        }
    }

    @Override
    @Transactional
    public boolean deleteUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User Id is required");
        }

        Optional<User> user = userRepository.findById(userId);

        if (user.isPresent()) {
            userRepository.deleteById(userId);
            return true;
        }
        else {
            throw new ResourceNotFoundException("User with given id doesnot exist");
        }
    }

    @Override
    public Iterable<UserDTO> getAllUsers() {
        return userRepository.findAll().stream().map((User user) -> {
            return modelMapper.map(user, UserDTO.class);
        }).toList();
    }
}
