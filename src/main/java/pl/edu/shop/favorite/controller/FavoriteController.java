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
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserService userService;

    @GetMapping
    public List<FavoriteItemResponse> list(Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return favoriteService.list(userService.getByEmail(principal.getEmail()));
    }

    @PostMapping("/{productId}")
    public void addProductToFavorite(Authentication auth, @PathVariable Long productId) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        favoriteService.addProductToFavorite(userService.getByEmail(principal.getEmail()), productId);
    }

    @DeleteMapping("/{productId}")
    public void removeProductToFavorite(Authentication auth, @PathVariable Long productId) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        favoriteService.removeProductToFavorite(userService.getByEmail(principal.getEmail()), productId);
    }
}
