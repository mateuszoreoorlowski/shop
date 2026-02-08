package pl.edu.shop.favorite.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pl.edu.shop.favorite.dto.FavoriteItemResponse;
import pl.edu.shop.favorite.service.FavoriteService;
import pl.edu.shop.security.UserPrincipal;
import pl.edu.shop.user.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserService userService;

    @GetMapping
    public List<FavoriteItemResponse> list(Authentication auth) {
        UserPrincipal p = (UserPrincipal) auth.getPrincipal();
        return favoriteService.list(userService.getByEmail(p.getEmail()));
    }

    @PostMapping("/{productId}")
    public void add(Authentication auth, @PathVariable Long productId) {
        UserPrincipal p = (UserPrincipal) auth.getPrincipal();
        favoriteService.add(userService.getByEmail(p.getEmail()), productId);
    }

    @DeleteMapping("/{productId}")
    public void remove(Authentication auth, @PathVariable Long productId) {
        UserPrincipal p = (UserPrincipal) auth.getPrincipal();
        favoriteService.remove(userService.getByEmail(p.getEmail()), productId);
    }
}
