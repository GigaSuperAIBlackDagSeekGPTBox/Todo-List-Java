package com.dagai.todo_app;

import java.time.LocalDateTime;
import java.util.ArrayList;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody AuthRequestDto authRequest) {
        if(userRepository.existsUsersByUsername(authRequest.username())){
            throw new IllegalArgumentException("Error: Username '" + authRequest.username() + "' is already taken!");
        }
        if(userRepository.existsUsersByEmail(authRequest.email())){
            throw new IllegalArgumentException("Error: Email '" + authRequest.email() + " is already taken!");
        }

        String hashed = passwordEncoder.encode(authRequest.password());

        UserEntity user = new UserEntity(
            null,
            authRequest.username(),
            authRequest.email(),
            hashed,
            UserRole.User,
            new ArrayList<>(),
            LocalDateTime.now()
        );

        userRepository.save(user);
        
        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody AuthRequestDto authRequest) {
        Authentication authentication = null;
        
        authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.username(),
                    authRequest.password())
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtService.generateToken(authentication);
        
        return ResponseEntity.ok(new AuthResponseDto(jwt));
    }
    
    
}
