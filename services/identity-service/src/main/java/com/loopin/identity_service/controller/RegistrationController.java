package com.loopin.identity_service.controller;

import com.loopin.identity_service.dto.request.RegistrationRequest;
import com.loopin.common.response.ApiResponse;
import com.loopin.identity_service.dto.response.RegistrationResponse;
import com.loopin.identity_service.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(@Valid @RequestBody RegistrationRequest request){
        RegistrationResponse registrationResponse=registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User Registered Successfully",registrationResponse));

    }

}
