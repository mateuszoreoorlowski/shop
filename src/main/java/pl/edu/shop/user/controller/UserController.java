package pl.edu.shop.user.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.shop.security.UserPrincipal;
import pl.edu.shop.user.dto.UserResponse;

@RestController
@RequestMapping("/api/me")
public class UserController {

    @GetMapping
    public UserResponse recognize(Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return new UserResponse(principal.getId(), principal.getEmail(), principal.getRole());
    }
}
