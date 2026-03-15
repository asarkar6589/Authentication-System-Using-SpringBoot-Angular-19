package com.arnab.authentication.Authentication_Application_Backend.Controllers.User;

import com.arnab.authentication.Authentication_Application_Backend.DTO.UserDTO;
import com.arnab.authentication.Authentication_Application_Backend.Services.User.UserServiceImplementation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/v1/user")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImplementation userServiceImplementation;

    // Tomorrow make new postman collection & test these 2 APIs

    @PostMapping("/create")
    public ResponseEntity<UserDTO> createUser(@RequestBody UserDTO userDTO) {
        try {
            UserDTO createdUser = userServiceImplementation.registerUser(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<Iterable<UserDTO>> getAllUsers() {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(userServiceImplementation.getAllUsers());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(userServiceImplementation.getUserByEmail(email));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UserDTO> updateUserById(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(userServiceImplementation.updateUser(userDTO, id));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Boolean> deleteUserById(@PathVariable Long id) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(userServiceImplementation.deleteUser(id));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
