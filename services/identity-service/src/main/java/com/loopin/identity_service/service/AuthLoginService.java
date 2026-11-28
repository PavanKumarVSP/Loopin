package com.loopin.identity_service.service;

import com.loopin.identity_service.dto.request.LoginRequest;
import com.loopin.identity_service.dto.response.LoginResponse;
import com.loopin.identity_service.entity.User;
import com.loopin.identity_service.repository.UserRepository;
import com.loopin.identity_service.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.loopin.identity_service.constants.AccountStatusConstants.ACTIVE;

@Service
public class AuthLoginService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    public AuthLoginService(PasswordEncoder passwordEncoder,UserRepository userRepository,JwtService jwtService){
    this.passwordEncoder=passwordEncoder;
    this.userRepository=userRepository;
    this.jwtService=jwtService;
    }


    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest){
        String email= loginRequest.email();

        if (!userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Email Id is not available");
        }

        User user = userRepository.findByEmail(email.trim()).orElseThrow(() -> new IllegalArgumentException("User email not available"));

        if(!passwordEncoder.matches(loginRequest.password(), user.getPasswordHash())){
            throw new BadCredentialsException("Incorrect Password");
        }

        if(ACTIVE.equalsIgnoreCase(user.getAccountStatus().getStatusCode())){
            throw new BadCredentialsException("Account status is in-active");
        }

        String accessToken = jwtService.generateToken(user.getUsername());

        System.out.println("Access Token Generated");

        return new LoginResponse(accessToken,"Bearer",jwtExpiration/1000);


    }

}
