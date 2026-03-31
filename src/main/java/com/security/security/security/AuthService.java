package com.security.security.security;

import com.security.security.dto.LoginRequest;
import com.security.security.dto.RequestRegister;
import com.security.security.dto.TokenPair;
import com.security.security.model.User;
import com.security.security.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public void registerUser(RequestRegister requestRegister){
        if(userRepository.existsByUsername(requestRegister.getUsername())){
            throw new IllegalArgumentException("Username is alredy in use");
        };

        // create new user
        User user =new User();
        user.setFullName(requestRegister.getFullName());
        user.setUsername(requestRegister.getUsername());
        user.setPassword(passwordEncoder.encode(requestRegister.getPassword()));
        user.setRole(requestRegister.getRole());
        // save
        System.out.println("User data : "+user);
        userRepository.save(user);

    }

    public TokenPair login(LoginRequest loginRequest){
        Authentication authentication= authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),
                        loginRequest.getPassword())
        );
        // set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate TokenPair
        return jwtService.generateTokenPair(authentication);
    }

}

