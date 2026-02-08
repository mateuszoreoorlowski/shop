package pl.edu.shop.favorite.service;

import pl.edu.shop.favorite.dto.FavoriteItemResponse;
import pl.edu.shop.user.domain.User;

import java.util.List;

public interface FavoriteService {
    void add(User user, Long productId);
    void remove(User user, Long productId);
    List<FavoriteItemResponse> list(User user);
}
