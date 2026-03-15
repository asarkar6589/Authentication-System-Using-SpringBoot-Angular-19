package com.arnab.authentication.Authentication_Application_Backend.Config;

import com.arnab.authentication.Authentication_Application_Backend.Security.JWTAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    /*

        We don't want the user details that spring is generating, we want to have our own user, that's why we are creating an object of UserDetailsService. We have overridden the default UserDetailsService implementation. Now that default email password is not required.

        @Bean
            public UserDetailsService userDetailsService() {
                User.UserBuilder userBuilder = User.withDefaultPasswordEncoder();

                /*

                    Since we are using default password encoder, we don't have to encode the password. Now this UserDetails is an interface. It has a couple of methods. Spring uses this interface to get user details.

                    Now the "User" that we mentioned above is a class which implements UserDetails interface. The User class stores basic information about the user. If you see carefully, we are storing the reference of User object inside UserDetails interface. So with the help of the UserDetails interface we can get the password, username etc. of the current user.

                    We can create multiple other UserDetails. But all those users will be in memory. Meaning they will be able to log in but these users are not coming from the db.

                    Now we don't want this that only a certain number of in memory users can log in. We want all the users that are registered in our DB should be able to log in. Now spring uses default "User". But for us, "User" object is different. And spring always uses UserDetails interface to get the details of the current User.
                    So if we extend our "User" with this UserDetails interface, then our job is done. Because now if spring calls UserDetails interface to get the information of the user, then it will give the information of our "User" & not the "User" of spring. So we will go to our "User" entity & extend it with UserDetails.

                    Now once we are done with that, we don't even need this UserDetailsService class.


                    UserDetails user = userBuilder.username("Arnab").password("password").roles("ADMIN").build();
                    UserDetails user2 = userBuilder.username("Rahul").password("password").roles("ADMIN").build();



                    We are returning InMemoryUserDetailsManager() because it's an implementation class UserDetailsService.
                return new InMemoryUserDetailsManager(user, user2);
        }

    */

    private final JWTAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // now by default spring will use this method to encrypt password.
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /*

        Now there will be one problem. Currently, all the APIs are protected including the /register API, but if the register API is protected, then how will the user register ? So we have to do something such that this route should be skipped from the protection. For that we have to customize the SecurityFilterChain

    */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        // requestMatchers means if we give any endpoint or any regex, then it will permit those API without authentication.

        // httpBasic means we are going with the basic authentication. We can use form based login or other things as well.

        // Since we customized the SecurityFilterChain, so we have to customize the csrf token as well. But still it's giving error, so we will disable it. if frontend and backend are both different then we don't have to care about this token. So we can disable it
        httpSecurity.csrf(e -> e.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // it means we dont have to store any information on server
                .authorizeHttpRequests(authorizeHttpRequests ->
                        authorizeHttpRequests.requestMatchers("/api/v1/auth/register").permitAll()
                                .requestMatchers("/api/v1/auth/login").permitAll()
                                .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, e) -> {
                    // this will be the entry point if a client tries to access any Resource without authenticated.
                    response.setStatus(401);
                    response.setContentType("application/json");
                    String error = (String)request.getAttribute("error"), message = e.getMessage();

                    if (error != null) {
                        message = error;
                    }

                    Map<String, Object> errorMap = Map.of("message", message, "status", 401);

                    // converting this map into string so that we can pass it as JSON
                    var objectMapper = new ObjectMapper();
                    response.getWriter().write(objectMapper.writeValueAsString(errorMap));
                }))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); // this is the step where we are actually inserting our own filter. We need this before username and password filter so we are using addFilterBefore

        return httpSecurity.build();
    }


}
