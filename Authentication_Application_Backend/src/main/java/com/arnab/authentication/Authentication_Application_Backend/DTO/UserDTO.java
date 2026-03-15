package com.arnab.authentication.Authentication_Application_Backend.DTO;

import com.arnab.authentication.Authentication_Application_Backend.Enums.Provider;
import lombok.*;

import java.time.Instant;
import java.util.Set;

// DTO stands from Data transfer object. Both Entity & DTO are same class. Entity will be used by repository and DTO will be used by controllers, services etc.

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String password;
    private String name;
    private String photo;
    private boolean enable = true;
    private Instant createdAt;
    private Instant updatedAt;
    private Provider provider = Provider.LOCAL;
    private Set<RoleDTO> roles;
}
