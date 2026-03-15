package com.arnab.authentication.Authentication_Application_Backend.Entities;

import com.arnab.authentication.Authentication_Application_Backend.Enums.Provider;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Entity
// give correct name of schema else it will throw exception & table will not be created
@Table(name = "user", schema = "user_schema")
@Getter // we don't have to make any getter function for the fields
@Setter // we don't have to make any setter function for the fields
@NoArgsConstructor
@AllArgsConstructor
@Builder // we will use builder pattern as well.
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotNull(message = "Email is required")
    private String email;

    @NotNull(message = "Password is required")
    private String password;

    @NotNull(message = "Name is required")
    private String name;
    private String photo;
    private boolean enable = true;
    private Instant createdAt;
    private Instant updatedAt;

    /*

        Now we also have to keep a track of how the user logged in like via normal email, password, google, facebook etc
        By default we are setting to LOCAL. Now this is not string, neither integer. So how it will be stored in the DB ? For that we have to use one more annotation called Enumerated. And in the type we have sepcified it as string.
        Means if we have selected LOCAL, the in DB it will be stored as "LOCAL"
    */
    @Enumerated(EnumType.STRING)
    private Provider provider = Provider.LOCAL;

    /*

        Here we are storing set of roles. Means a single user can have multiple roles like admin, guest, manager etc.
        So it's kind of one to many mapping.

        Simillary from Roles prespective, a single role can be assigned to multiple user. So from here also the relation is like one to many mapping.

        From these 2 statements we can say that multiple users can have multiple roles. Also multiple roles can be assigned to multiple users. So it's a Many to many mapping.

        FetchType.EAGER means when we will be fetching the users details, we will automatically get the details of the roles.

        Now understand this thing :
        -------------------------

        We have 2 tables in our DB. First on is "users" & second one is "role". In actual SQL table, we cannot store any array or set kind of thing. So as a result, it will create a separate Join Table which will have 2 columns i.e. user_id & role_id. We can aslo give name to this join table by using @JoinTable annotation

        Important note :

        joinColumns = {
            @JoinColumn(name = "user_id"),
            @JoinColumn(name = "role_id")
        }

        We cannot use this because we have only 1 primary key

    */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_role", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"), schema = "user_schema")
    private Set<Role> roles;

    /*

        Now we will create one method which we want that it should execute just before the creation of any enitity or we can say before the saving the object into the DB, this method should be executed. For that we will use @PrePersist annotation.

        Simillarly @PreUpdate method will execute just before an entity is getting executed.
    */
    @PrePersist
    protected void onCreate() {
        // Instant is nothing but time in java
        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        Instant now = Instant.now();
        this.updatedAt = now;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // This will take all the roles but we have to convert it to GrantedAuthority
        List<SimpleGrantedAuthority> autorities = this.roles.stream().map((Role role) -> {
            return new SimpleGrantedAuthority(role.getRoleName());
        }).toList();

        return autorities;
    }

    @Override
    public String getUsername() {
        return this.getEmail(); // we will consider the email as the username
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // acount is not expired
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // account is not locked
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // credentials is not expired
    }

    @Override
    public boolean isEnabled() {
        return this.enable;
    }
}
