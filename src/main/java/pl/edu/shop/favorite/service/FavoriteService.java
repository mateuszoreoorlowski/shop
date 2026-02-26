package pl.edu.shop.favorite.service;

import pl.edu.shop.favorite.dto.FavoriteItemResponse;
import pl.edu.shop.user.domain.User;

import java.util.List;

public interface FavoriteService {
    void addProductToFavorite(User user, Long productId);

    void removeProductToFavorite(User user, Long productId);

    List<FavoriteItemResponse> list(User user);
}
