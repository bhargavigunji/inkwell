package com.inkwell.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = " is required")
    @Size(min = 3, max = 50, message = "must be 3 to 50 characters")
    private String username;

    @NotBlank(message = " is required")
    @Email(message = "must be valid email")
    private String email;

    @NotBlank(message = " is required")
    @Size(min = 8, max = 72, message = "must be 8 to 72 characters")
    private String password;
}
