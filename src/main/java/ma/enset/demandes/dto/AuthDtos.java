package ma.enset.demandes.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public static class RegisterRequest {
        @NotBlank public String username;
        @NotBlank public String password;
    }

    public static class LoginRequest {
        @NotBlank public String username;
        @NotBlank public String password;
    }

    public static class TokenResponse {
        public String token;
        public String role;
        public TokenResponse(String token, String role) { this.token = token; this.role = role; }
    }
}
