package com.loopin.identity_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email should not be blank")
        @Email(message="Please Enter Valid Email Address")
        String email,

        @NotBlank(message = "Password should not be blank")
        String password
) {

}
