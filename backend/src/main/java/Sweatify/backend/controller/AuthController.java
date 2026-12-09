package Sweatify.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.service.AuthService;
import Sweatify.backend.service.AuthService.AuthResult;
import Sweatify.backend.service.AuthService.LoginRequest;
import Sweatify.backend.service.AuthService.RegistrationRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResult register(@RequestBody RegistrationRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResult login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
