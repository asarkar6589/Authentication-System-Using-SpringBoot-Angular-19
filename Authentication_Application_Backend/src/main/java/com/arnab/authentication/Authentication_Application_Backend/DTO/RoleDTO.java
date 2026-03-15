package com.arnab.authentication.Authentication_Application_Backend.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDTO {
    private Long id;
    private String roleName;
    private String roleDescription;
}
