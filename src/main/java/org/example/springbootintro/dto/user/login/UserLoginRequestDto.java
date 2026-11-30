package org.example.springbootintro.dto.user.login;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record UserLoginRequestDto(
        @NotBlank
        String email,
        @Size(min = 8, max = 20)

        @NotEmpty
        @Size(min = 8, max = 20)
        String password
) {

}
