package com.loopin.identity_service.controller;

import com.loopin.identity_service.dto.request.LoginRequest;
import com.loopin.common.response.ApiResponse;
import com.loopin.identity_service.dto.response.LoginResponse;
import com.loopin.identity_service.service.AuthLoginService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping ("/api/v1/auth")
public class AuthLoginController {

    private AuthLoginService authLoginService;
    public AuthLoginController(AuthLoginService authLoginService){
        this.authLoginService=authLoginService;

    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest){
        LoginResponse loginResponse = authLoginService.login(loginRequest);
        return  ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Login Successfull",loginResponse));

    }

}
