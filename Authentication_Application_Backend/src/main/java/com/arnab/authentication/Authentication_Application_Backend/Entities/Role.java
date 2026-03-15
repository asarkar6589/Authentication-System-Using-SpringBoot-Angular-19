package com.arnab.authentication.Authentication_Application_Backend.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;


// give correct name of schema else it will throw exception & table will not be created
@Table(name = "role", schema = "user_schema")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotNull(message = "Role name is required")
    private String roleName;
    private String roleDescription;
}
