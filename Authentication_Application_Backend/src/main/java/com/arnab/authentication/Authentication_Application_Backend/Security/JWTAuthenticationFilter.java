package com.arnab.authentication.Authentication_Application_Backend.Security;

import com.arnab.authentication.Authentication_Application_Backend.Entities.User;
import com.arnab.authentication.Authentication_Application_Backend.Repositories.UserRepository;
import com.arnab.authentication.Authentication_Application_Backend.Services.auth.JWTService;
import io.jsonwebtoken.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.Jws;

import java.io.IOException;
import java.util.List;

// OncePerRequestFilter -> This class extends the GenericFilterBean & GenericFilterBean implements Filter Interface.
@Component
@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    private final JWTService jwtService;
    private final UserRepository userRepository;
    private final Logger logger = LoggerFactory.getLogger(JWTAuthenticationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // First fetch the authorization header
        String header = request.getHeader("Authorization");
        logger.info("Authorization header : {}", header); //

        if (header != null && header.startsWith("Bearer ")) {
            // Second, extract the token
            String token = header.substring(7); // because we to skip "Bearer"

            // Third, we have to parse the token, but it can throw some exceptions, so we have to handle those
            try {

                // If it's refresh token, then we will not go forward.
                if (!jwtService.isAccessToken(token)) {
                    filterChain.doFilter(request, response);
                    return;
                }
                Jws<Claims> parse = jwtService.parseRefreshToken(token);
                Claims claims = parse.getPayload();
                Long userId = Long.parseLong(claims.getSubject());

                userRepository.findById(userId).ifPresent((User user) -> {
                    // one extra check if user is enabled or not.
                    if (user.isEnabled()) {
                        // Now if we got the user, then we can do various things here.
                        List<SimpleGrantedAuthority> authorities = user.getRoles() == null ? List.of() : user.getRoles().stream().map(role -> {
                            return new SimpleGrantedAuthority(role.getRoleName());
                        }).toList();

                        // Fourth, now once we got the information of the user, now we have to set the authentication.

                        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);

                        usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        // Fifth step : Most important one, to set the authentication to security context.
                        if (SecurityContextHolder.getContext().getAuthentication() == null) {
                            SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                        }

                        // Sixth, now once the filter is done, we have to use this filter in the security configuration filter.
                    }
                });
            } catch (ExpiredJwtException e) {
                // We can pass our own message, now this message we can use in the SecurityConfig.java file where we are catching the exception if the request is not authenticated.
                request.setAttribute("error", "Expired Token");
            } catch (Exception e) {
                // We can pass our own message, now this message we can use in the SecurityConfig.java file where we are catching the exception if the request is not authenticated.
                request.setAttribute("error", "Invalid Token");
            }
        }

        filterChain.doFilter(request, response);
    }

    // We don't want that this filter should execute while my auth APIs are being executed.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return request.getRequestURI().contains("/api/v1/auth");
    }
}
