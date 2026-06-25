package com.aaryansharma.payflow.auth;

import com.aaryansharma.payflow.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demo token endpoint. In a real system the credentials would be verified
 * against a user store; here any non-blank credentials yield a signed JWT so
 * the secured payment endpoints can be exercised end-to-end.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public record TokenRequest(@NotBlank String username, @NotBlank String password) {
    }

    @PostMapping("/token")
    public Map<String, String> token(@Valid @RequestBody TokenRequest request) {
        String token = jwtService.generateToken(request.username());
        return Map.of("token", token, "tokenType", "Bearer");
    }
}
