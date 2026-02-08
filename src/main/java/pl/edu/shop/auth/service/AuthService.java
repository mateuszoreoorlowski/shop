package pl.edu.shop.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import pl.edu.shop.auth.dto.AuthResponse;
import pl.edu.shop.auth.dto.LoginRequest;
import pl.edu.shop.auth.dto.RegisterRequest;
import pl.edu.shop.exception.ConflictException;
import pl.edu.shop.exception.UnauthorizedException;
import pl.edu.shop.security.JwtService;
import pl.edu.shop.user.domain.Role;
import pl.edu.shop.user.domain.User;
import pl.edu.shop.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already used");
        }
        User u = new User();
        u.setEmail(req.getEmail().toLowerCase());
        u.setPasswordHash(encoder.encode(req.getPassword()));
        u.setRole(Role.USER);
        userRepository.save(u);

        String token = jwtService.generateToken(u.getEmail(), u.getRole().name());
        return new AuthResponse(token, u.getEmail(), u.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        User u = userRepository.findByEmail(req.getEmail().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!encoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        String token = jwtService.generateToken(u.getEmail(), u.getRole().name());
        return new AuthResponse(token, u.getEmail(), u.getRole().name());
    }
}
