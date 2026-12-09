package Sweatify.backend.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.User;
import Sweatify.backend.model.enums.UserRole;
import Sweatify.backend.repository.UserRepository;

@Service
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtEncoder jwtEncoder;
    private final long expirationMinutes;

    public AuthService(UserService userService,
                       UserRepository userRepository,
                       JwtEncoder jwtEncoder,
                       @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtEncoder = jwtEncoder;
        if (expirationMinutes <= 0) {
            throw new IllegalArgumentException("JWT expiration must be greater than zero minutes");
        }
        this.expirationMinutes = expirationMinutes;
    }

    public AuthResult register(RegistrationRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Registration details are required");
        }
        validateCredentials(request.email(), request.password());
        User user = new User();
        user.setEmail(request.email().trim());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setHomeCity(request.homeCity());
        user.setTagline(request.tagline());
        user.setAboutMe(request.aboutMe());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User created = userService.create(user);
        return issueToken(created);
    }

    public AuthResult login(LoginRequest request) {
        if (request == null || request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(candidate -> candidate.getPasswordHash() != null
                        && passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));
        return issueToken(user);
    }

    public void changePassword(User user, PasswordChangeRequest request) {
        if (request == null || request.currentPassword() == null || request.newPassword() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "currentPassword and newPassword are required");
        }
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
        }
        if (request.newPassword().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "newPassword must be at least 8 characters long");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private AuthResult issueToken(User user) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(expirationMinutes, ChronoUnit.MINUTES);
        UserRole role = user.getRole() == null ? UserRole.PLAYER : user.getRole();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toHexString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("roles", List.of(role.name()))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthResult(token, "Bearer", expirationMinutes * 60, user);
    }

    private void validateCredentials(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }
        if (password.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be at least 8 characters long");
        }
    }

    public record RegistrationRequest(String email, String password, String firstName, String lastName,
                                      String phone, String homeCity, String tagline, String aboutMe) {}

    public record LoginRequest(String email, String password) {}

    public record PasswordChangeRequest(String currentPassword, String newPassword) {}

    public record AuthResult(String accessToken, String tokenType, long expiresIn, User user) {}
}
